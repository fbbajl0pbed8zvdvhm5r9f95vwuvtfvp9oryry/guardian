package net.minecraft.network;

import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.DefaultEventLoopGroup;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.Queue;
import java.util.concurrent.RejectedExecutionException;
import javax.annotation.Nullable;
import javax.crypto.Cipher;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.BundlerInfo;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundDisconnectPacket;
import net.minecraft.network.protocol.login.ClientboundLoginDisconnectPacket;
import net.minecraft.server.RunningOnDifferentThreadException;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.Validate;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

public class Connection extends SimpleChannelInboundHandler<Packet<?>> {
    private static final float AVERAGE_PACKETS_SMOOTHING = 0.75F;
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Marker ROOT_MARKER = MarkerFactory.getMarker("NETWORK");
    public static final Marker PACKET_MARKER = Util.make(MarkerFactory.getMarker("NETWORK_PACKETS"), marker -> marker.add(ROOT_MARKER));
    public static final Marker PACKET_RECEIVED_MARKER = Util.make(MarkerFactory.getMarker("PACKET_RECEIVED"), marker -> marker.add(PACKET_MARKER));
    public static final Marker PACKET_SENT_MARKER = Util.make(MarkerFactory.getMarker("PACKET_SENT"), marker -> marker.add(PACKET_MARKER));
    public static final AttributeKey<ConnectionProtocol> ATTRIBUTE_PROTOCOL = AttributeKey.valueOf("protocol");
    public static final LazyLoadedValue<NioEventLoopGroup> NETWORK_WORKER_GROUP = new LazyLoadedValue<>(
        () -> new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build())
    );
    public static final LazyLoadedValue<EpollEventLoopGroup> NETWORK_EPOLL_WORKER_GROUP = new LazyLoadedValue<>(
        () -> new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).build())
    );
    public static final LazyLoadedValue<DefaultEventLoopGroup> LOCAL_WORKER_GROUP = new LazyLoadedValue<>(
        () -> new DefaultEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Local Client IO #%d").setDaemon(true).build())
    );
    private final PacketFlow receiving;
    /**
     * The queue for packets that get sent before the channel is connected.
     * Every tick or whenever a new packet is sent the connection will try to flush this queue, if the channel has since finished connecting.
     */
    private final Queue<Connection.PacketHolder> queue = Queues.newConcurrentLinkedQueue();
    /**
     * The active channel
     */
    private Channel channel;
    /**
     * The address of the remote party
     */
    private SocketAddress address;
    /**
     * The PacketListener instance responsible for processing received packets
     */
    private PacketListener packetListener;
    /**
     * A Component indicating why the network has shutdown.
     */
    private Component disconnectedReason;
    private boolean encrypted;
    private boolean disconnectionHandled;
    private int receivedPackets;
    private int sentPackets;
    private float averageReceivedPackets;
    private float averageSentPackets;
    private int tickCount;
    private boolean handlingFault;
    @Nullable
    private volatile Component delayedDisconnect;

    public Connection(PacketFlow receiving) {
        this.receiving = receiving;
    }

    @Override
    public void channelActive(ChannelHandlerContext context) throws Exception {
        super.channelActive(context);
        this.channel = context.channel();
        this.address = this.channel.remoteAddress();

        try {
            this.setProtocol(ConnectionProtocol.HANDSHAKING);
        } catch (Throwable throwable) {
            LOGGER.error(LogUtils.FATAL_MARKER, "Failed to change protocol to handshake", throwable);
        }

        if (this.delayedDisconnect != null) {
            this.disconnect(this.delayedDisconnect);
        }
    }

    /**
     * Sets the new connection state and registers which packets this channel may send and receive
     */
    public void setProtocol(ConnectionProtocol newState) {
        this.channel.attr(ATTRIBUTE_PROTOCOL).set(newState);
        this.channel.attr(BundlerInfo.BUNDLER_PROVIDER).set(newState);
        this.channel.config().setAutoRead(true);
        LOGGER.debug("Enabled auto read");
    }

    @Override
    public void channelInactive(ChannelHandlerContext context) {
        this.disconnect(Component.translatable("disconnect.endOfStream"));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext context, Throwable exception) {
        if (exception instanceof SkipPacketException) {
            LOGGER.debug("Skipping packet due to errors", exception.getCause());
        } else {
            boolean bl = !this.handlingFault;
            this.handlingFault = true;
            if (this.channel.isOpen()) {
                if (exception instanceof TimeoutException) {
                    LOGGER.debug("Timeout", exception);
                    this.disconnect(Component.translatable("disconnect.timeout"));
                } else {
                    Component component = Component.translatable("disconnect.genericReason", "Internal Exception: " + exception);
                    if (bl) {
                        LOGGER.debug("Failed to sent packet", exception);
                        ConnectionProtocol connectionProtocol = this.getCurrentProtocol();
                        Packet<?> packet = connectionProtocol == ConnectionProtocol.LOGIN
                            ? new ClientboundLoginDisconnectPacket(component)
                            : new ClientboundDisconnectPacket(component);
                        this.send(packet, PacketSendListener.thenRun(() -> this.disconnect(component)));
                        this.setReadOnly();
                    } else {
                        LOGGER.debug("Double fault", exception);
                        this.disconnect(component);
                    }
                }
            }
        }
    }

    protected void channelRead0(ChannelHandlerContext context, Packet<?> packet) {
        if (this.channel.isOpen()) {
            try {
                genericsFtw(packet, this.packetListener);
            } catch (RunningOnDifferentThreadException var4) {
            } catch (RejectedExecutionException rejectedExecutionException) {
                this.disconnect(Component.translatable("multiplayer.disconnect.server_shutdown"));
            } catch (ClassCastException classCastException) {
                LOGGER.error("Received {} that couldn't be processed", packet.getClass(), classCastException);
                this.disconnect(Component.translatable("multiplayer.disconnect.invalid_packet"));
            }

            this.receivedPackets++;
        }
    }

    private static <T extends PacketListener> void genericsFtw(Packet<T> packet, PacketListener listener) {
        packet.handle((T)listener);
    }

    /**
     * Sets the {@link net.minecraft.network.PacketListener} for this {@code Connection}, no checks are made if this listener is suitable for the particular connection state (protocol)
     */
    public void setListener(PacketListener handler) {
        Validate.notNull(handler, "packetListener");
        this.packetListener = handler;
    }

    public void send(Packet<?> packet) {
        this.send(packet, null);
    }

    public void send(Packet<?> packet, @Nullable PacketSendListener sendListener) {
        if (this.isConnected()) {
            this.flushQueue();
            this.sendPacket(packet, sendListener);
        } else {
            this.queue.add(new Connection.PacketHolder(packet, sendListener));
        }
    }

    /**
     * Will commit the packet to the channel. If the current thread 'owns' the channel it will write and flush the packet, otherwise it will add a task for the channel eventloop thread to do that.
     */
    private void sendPacket(Packet<?> packet, @Nullable PacketSendListener sendListener) {
        ConnectionProtocol connectionProtocol = ConnectionProtocol.getProtocolForPacket(packet);
        ConnectionProtocol connectionProtocol2 = this.getCurrentProtocol();
        this.sentPackets++;
        if (connectionProtocol2 != connectionProtocol) {
            if (connectionProtocol == null) {
                throw new IllegalStateException("Encountered packet without set protocol: " + packet);
            }

            LOGGER.debug("Disabled auto read");
            this.channel.config().setAutoRead(false);
        }

        if (this.channel.eventLoop().inEventLoop()) {
            this.doSendPacket(packet, sendListener, connectionProtocol, connectionProtocol2);
        } else {
            this.channel.eventLoop().execute(() -> this.doSendPacket(packet, sendListener, connectionProtocol, connectionProtocol2));
        }
    }

    private void doSendPacket(Packet<?> packet, @Nullable PacketSendListener sendListener, ConnectionProtocol newProtocol, ConnectionProtocol currentProtocol) {
        if (newProtocol != currentProtocol) {
            this.setProtocol(newProtocol);
        }

        ChannelFuture channelFuture = this.channel.writeAndFlush(packet);
        if (sendListener != null) {
            channelFuture.addListener(future -> {
                if (future.isSuccess()) {
                    sendListener.onSuccess();
                } else {
                    Packet<?> packetx = sendListener.onFailure();
                    if (packetx != null) {
                        ChannelFuture channelFuturex = this.channel.writeAndFlush(packetx);
                        channelFuturex.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
                    }
                }
            });
        }

        channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    private ConnectionProtocol getCurrentProtocol() {
        return this.channel.attr(ATTRIBUTE_PROTOCOL).get();
    }

    /**
     * Will iterate through the outboundPacketQueue and dispatch all Packets
     */
    private void flushQueue() {
        if (this.channel != null && this.channel.isOpen()) {
            synchronized (this.queue) {
                Connection.PacketHolder packetHolder;
                while ((packetHolder = this.queue.poll()) != null) {
                    this.sendPacket(packetHolder.packet, packetHolder.listener);
                }
            }
        }
    }

    /**
     * Checks timeouts and processes all packets received
     */
    public void tick() {
        this.flushQueue();
        if (this.packetListener instanceof TickablePacketListener tickablePacketListener) {
            tickablePacketListener.tick();
        }

        if (!this.isConnected() && !this.disconnectionHandled) {
            this.handleDisconnection();
        }

        if (this.channel != null) {
            this.channel.flush();
        }

        if (this.tickCount++ % 20 == 0) {
            this.tickSecond();
        }
    }

    protected void tickSecond() {
        this.averageSentPackets = Mth.lerp(0.75F, this.sentPackets, this.averageSentPackets);
        this.averageReceivedPackets = Mth.lerp(0.75F, this.receivedPackets, this.averageReceivedPackets);
        this.sentPackets = 0;
        this.receivedPackets = 0;
    }

    /**
     * Returns the socket address of the remote side. Server-only.
     */
    public SocketAddress getRemoteAddress() {
        return this.address;
    }

    /**
     * Closes the channel with a given reason. The reason is stored for later and will be used for informational purposes (info log on server,
     * disconnection screen on the client). This method is also called on the client when the server requests disconnection via
     * {@code ClientboundDisconnectPacket}.
     * 
     * Closing the channel this way does not send any disconnection packets, it simply terminates the underlying netty channel.
     */
    public void disconnect(Component message) {
        if (this.channel == null) {
            this.delayedDisconnect = message;
        }

        if (this.isConnected()) {
            this.channel.close().awaitUninterruptibly();
            this.disconnectedReason = message;
        }
    }

    /**
     * True if this {@code Connection} uses a memory connection (single player game). False may imply both an active TCP connection or simply no active connection at all
     */
    public boolean isMemoryConnection() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }

    /**
     * The receiving packet direction (i.e. SERVERBOUND on the server and CLIENTBOUND on the client).
     */
    public PacketFlow getReceiving() {
        return this.receiving;
    }

    /**
     * The sending packet direction (i.e. SERVERBOUND on the client and CLIENTBOUND on the server)
     */
    public PacketFlow getSending() {
        return this.receiving.getOpposite();
    }

    /**
     * Prepares a clientside Connection for a network connection to a remote server.
     * Establishes a connection to the socket supplied and configures the channel pipeline. Returns the newly created instance.
     * 
     * @param useEpollIfAvailable whether to use an Epoll channel if it is available
     */
    public static Connection connectToServer(InetSocketAddress address, boolean useEpollIfAvailable) {
        Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        ChannelFuture channelFuture = connect(address, useEpollIfAvailable, connection);
        channelFuture.syncUninterruptibly();
        return connection;
    }

    public static ChannelFuture connect(InetSocketAddress address, boolean useEpollIfAvailable, final Connection connection) {
        Class<? extends SocketChannel> class_;
        LazyLoadedValue<? extends EventLoopGroup> lazyLoadedValue;
        if (Epoll.isAvailable() && useEpollIfAvailable) {
            class_ = EpollSocketChannel.class;
            lazyLoadedValue = NETWORK_EPOLL_WORKER_GROUP;
        } else {
            class_ = NioSocketChannel.class;
            lazyLoadedValue = NETWORK_WORKER_GROUP;
        }

        return new Bootstrap().group(lazyLoadedValue.get()).handler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel channel) {
                try {
                    channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                } catch (ChannelException var3) {
                }

                ChannelPipeline channelPipeline = channel.pipeline().addLast("timeout", new ReadTimeoutHandler(30));
                Connection.configureSerialization(channelPipeline, PacketFlow.CLIENTBOUND);
                channelPipeline.addLast("packet_handler", connection);
            }
        }).channel(class_).connect(address.getAddress(), address.getPort());
    }

    public static void configureSerialization(ChannelPipeline pipeline, PacketFlow flow) {
        PacketFlow packetFlow = flow.getOpposite();
        pipeline.addLast("splitter", new Varint21FrameDecoder())
            .addLast("decoder", new PacketDecoder(flow))
            .addLast("prepender", new Varint21LengthFieldPrepender())
            .addLast("encoder", new PacketEncoder(packetFlow))
            .addLast("unbundler", new PacketBundleUnpacker(packetFlow))
            .addLast("bundler", new PacketBundlePacker(flow));
    }

    /**
     * Prepares a clientside Connection for a local in-memory connection ("single player").
     * Establishes a connection to the socket supplied and configures the channel pipeline (only the packet handler is necessary,
     * since this is for an in-memory connection). Returns the newly created instance.
     */
    public static Connection connectToLocalServer(SocketAddress address) {
        final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        new Bootstrap().group(LOCAL_WORKER_GROUP.get()).handler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel channel) {
                ChannelPipeline channelPipeline = channel.pipeline();
                channelPipeline.addLast("packet_handler", connection);
            }
        }).channel(LocalChannel.class).connect(address).syncUninterruptibly();
        return connection;
    }

    /**
     * Enables encryption for this connection using the given decrypting and encrypting ciphers.
     * This adds new handlers to this connection's pipeline which handle the decrypting and encrypting.
     * This happens as part of the normal network handshake.
     * 
     * @see net.minecraft.network.protocol.login.ClientboundHelloPacket
     * @see net.minecraft.network.protocol.login.ServerboundKeyPacket
     */
    public void setEncryptionKey(Cipher decryptingCipher, Cipher encryptingCipher) {
        this.encrypted = true;
        this.channel.pipeline().addBefore("splitter", "decrypt", new CipherDecoder(decryptingCipher));
        this.channel.pipeline().addBefore("prepender", "encrypt", new CipherEncoder(encryptingCipher));
    }

    public boolean isEncrypted() {
        return this.encrypted;
    }

    /**
     * Returns {@code true} if this {@code Connection} has an active channel, {@code false} otherwise.
     */
    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
    }

    /**
     * Returns {@code true} while this connection is still connecting, i.e. {@link #channelActive} has not fired yet.
     */
    public boolean isConnecting() {
        return this.channel == null;
    }

    /**
     * Gets the current handler for processing packets
     */
    public PacketListener getPacketListener() {
        return this.packetListener;
    }

    /**
     * If this channel is closed, returns the exit message, null otherwise.
     */
    @Nullable
    public Component getDisconnectedReason() {
        return this.disconnectedReason;
    }

    /**
     * Switches the channel to manual reading modus
     */
    public void setReadOnly() {
        if (this.channel != null) {
            this.channel.config().setAutoRead(false);
        }
    }

    /**
     * Enables or disables compression for this connection. If {@code threshold} is >= 0 then a {@link CompressionDecoder} and {@link CompressionEncoder}
     * are installed in the pipeline or updated if they already exist. If {@code threshold} is < 0 then any such codec are removed.
     * 
     * Compression is enabled as part of the connection handshake when the server sends {@link net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket}.
     */
    public void setupCompression(int threshold, boolean validateDecompressed) {
        if (threshold >= 0) {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                ((CompressionDecoder)this.channel.pipeline().get("decompress")).setThreshold(threshold, validateDecompressed);
            } else {
                this.channel.pipeline().addBefore("decoder", "decompress", new CompressionDecoder(threshold, validateDecompressed));
            }

            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                ((CompressionEncoder)this.channel.pipeline().get("compress")).setThreshold(threshold);
            } else {
                this.channel.pipeline().addBefore("encoder", "compress", new CompressionEncoder(threshold));
            }
        } else {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                this.channel.pipeline().remove("decompress");
            }

            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                this.channel.pipeline().remove("compress");
            }
        }
    }

    /**
     * Checks if the channel is no longer active and if so, processes the disconnection
     * by notifying the current packet listener, which will handle things like removing the player from the world (serverside) or
     * showing the disconnection screen (clientside).
     */
    public void handleDisconnection() {
        if (this.channel != null && !this.channel.isOpen()) {
            if (this.disconnectionHandled) {
                LOGGER.warn("handleDisconnection() called twice");
            } else {
                this.disconnectionHandled = true;
                if (this.getDisconnectedReason() != null) {
                    this.getPacketListener().onDisconnect(this.getDisconnectedReason());
                } else if (this.getPacketListener() != null) {
                    this.getPacketListener().onDisconnect(Component.translatable("multiplayer.disconnect.generic"));
                }
            }
        }
    }

    public float getAverageReceivedPackets() {
        return this.averageReceivedPackets;
    }

    public float getAverageSentPackets() {
        return this.averageSentPackets;
    }

    static class PacketHolder {
        final Packet<?> packet;
        @Nullable
        final PacketSendListener listener;

        public PacketHolder(Packet<?> packet, @Nullable PacketSendListener listener) {
            this.packet = packet;
            this.listener = listener;
        }
    }
}

