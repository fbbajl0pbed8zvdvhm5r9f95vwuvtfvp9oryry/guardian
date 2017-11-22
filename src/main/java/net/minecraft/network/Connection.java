package net.minecraft.network;

import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalEventLoopGroup;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import javax.annotation.Nullable;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.encryption.PacketDecryptor;
import net.minecraft.network.encryption.PacketEncryptor;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.LazySupplier;
import net.minecraft.util.Tickable;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class Connection extends SimpleChannelInboundHandler<Packet<?>> {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER_NETWORK = MarkerManager.getMarker("NETWORK");
    public static final Marker MARKER_NETWORK_PACKETS = MarkerManager.getMarker("NETWORK_PACKETS", MARKER_NETWORK);
    public static final AttributeKey<NetworkProtocol> PROTOCOL = AttributeKey.valueOf("protocol");
    public static final LazySupplier<NioEventLoopGroup> NETWORK_GROUP = new LazySupplier<NioEventLoopGroup>() {
        protected NioEventLoopGroup load() {
            return new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build());
        }
    };
    public static final LazySupplier<EpollEventLoopGroup> EPOLL_NETWORK_GROUP = new LazySupplier<EpollEventLoopGroup>() {
        protected EpollEventLoopGroup load() {
            return new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Client IO #%d").setDaemon(true).build());
        }
    };
    public static final LazySupplier<LocalEventLoopGroup> LOCAL_NETWORK_GROUP = new LazySupplier<LocalEventLoopGroup>() {
        protected LocalEventLoopGroup load() {
            return new LocalEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Local Client IO #%d").setDaemon(true).build());
        }
    };
    private final PacketFlow flow;
    private final Queue<Connection.QueuedPacket> sendQueue = Queues.newConcurrentLinkedQueue();
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private Channel channel;
    private SocketAddress address;
    private PacketHandler listener;
    private Text disconnectReason;
    private boolean encrypted;
    private boolean disconnected;

    public Connection(PacketFlow packetFlow) {
        this.flow = packetFlow;
    }

    @Override
    public void channelActive(ChannelHandlerContext channelHandlerContext) throws Exception {
        super.channelActive(channelHandlerContext);
        this.channel = channelHandlerContext.channel();
        this.address = this.channel.remoteAddress();

        try {
            this.setProtocol(NetworkProtocol.HANDSHAKE);
        } catch (Throwable throwable) {
            LOGGER.fatal(throwable);
        }
    }

    public void setProtocol(NetworkProtocol networkProtocol) {
        this.channel.attr(PROTOCOL).set(networkProtocol);
        this.channel.config().setAutoRead(true);
        LOGGER.debug("Enabled auto read");
    }

    @Override
    public void channelInactive(ChannelHandlerContext channelHandlerContext) throws Exception {
        this.disconnect(new TranslatableText("disconnect.endOfStream"));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext channelHandlerContext, Throwable throwable) throws Exception {
        TranslatableText translatableText;
        if (throwable instanceof TimeoutException) {
            translatableText = new TranslatableText("disconnect.timeout");
        } else {
            translatableText = new TranslatableText("disconnect.genericReason", "Internal Exception: " + throwable);
        }

        LOGGER.debug(translatableText.getString(), throwable);
        this.disconnect(translatableText);
    }

    protected void channelRead0(ChannelHandlerContext channelHandlerContext, Packet<?> packet) throws Exception {
        if (this.channel.isOpen()) {
            try {
                handlePacket(packet, this.listener);
            } catch (DifferentThreadException var4) {
            }
        }
    }

    private static <T extends PacketHandler> void handlePacket(Packet<T> packet, PacketHandler packetHandler) {
        packet.handle((T)packetHandler);
    }

    public void setListener(PacketHandler packetHandler) {
        Validate.notNull(packetHandler, "packetListener");
        LOGGER.debug("Set listener of {} to {}", this, packetHandler);
        this.listener = packetHandler;
    }

    public void send(Packet<?> packet) {
        if (this.isConnected()) {
            this.flushQueue();
            this.doSend(packet, null);
        } else {
            this.lock.writeLock().lock();

            try {
                this.sendQueue.add(new Connection.QueuedPacket(packet));
            } finally {
                this.lock.writeLock().unlock();
            }
        }
    }

    public void send(
        Packet<?> packet,
        GenericFutureListener<? extends Future<? super Void>> genericFutureListener,
        GenericFutureListener<? extends Future<? super Void>>... genericFutureListeners
    ) {
        if (this.isConnected()) {
            this.flushQueue();
            this.doSend(packet, ArrayUtils.add(genericFutureListeners, 0, genericFutureListener));
        } else {
            this.lock.writeLock().lock();

            try {
                this.sendQueue.add(new Connection.QueuedPacket(packet, ArrayUtils.add(genericFutureListeners, 0, genericFutureListener)));
            } finally {
                this.lock.writeLock().unlock();
            }
        }
    }

    private void doSend(final Packet<?> packet, @Nullable final GenericFutureListener<? extends Future<? super Void>>[] genericFutureListeners) {
        final NetworkProtocol networkProtocol = NetworkProtocol.byPacket(packet);
        final NetworkProtocol networkProtocol2 = this.channel.attr(PROTOCOL).get();
        if (networkProtocol2 != networkProtocol) {
            LOGGER.debug("Disabled auto read");
            this.channel.config().setAutoRead(false);
        }

        if (this.channel.eventLoop().inEventLoop()) {
            if (networkProtocol != networkProtocol2) {
                this.setProtocol(networkProtocol);
            }

            ChannelFuture channelFuture = this.channel.writeAndFlush(packet);
            if (genericFutureListeners != null) {
                channelFuture.addListeners(genericFutureListeners);
            }

            channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        } else {
            this.channel.eventLoop().execute(new Runnable() {
                @Override
                public void run() {
                    if (networkProtocol != networkProtocol2) {
                        Connection.this.setProtocol(networkProtocol);
                    }

                    ChannelFuture channelFuture = Connection.this.channel.writeAndFlush(packet);
                    if (genericFutureListeners != null) {
                        channelFuture.addListeners(genericFutureListeners);
                    }

                    channelFuture.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
                }
            });
        }
    }

    private void flushQueue() {
        if (this.channel != null && this.channel.isOpen()) {
            this.lock.readLock().lock();

            try {
                while (!this.sendQueue.isEmpty()) {
                    Connection.QueuedPacket queuedPacket = this.sendQueue.poll();
                    this.doSend(queuedPacket.packet, queuedPacket.listeners);
                }
            } finally {
                this.lock.readLock().unlock();
            }
        }
    }

    public void tick() {
        this.flushQueue();
        if (this.listener instanceof Tickable) {
            ((Tickable)this.listener).tick();
        }

        if (this.channel != null) {
            this.channel.flush();
        }
    }

    public SocketAddress getAddress() {
        return this.address;
    }

    public void disconnect(Text text) {
        if (this.channel.isOpen()) {
            this.channel.close().awaitUninterruptibly();
            this.disconnectReason = text;
        }
    }

    public boolean isLocal() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }

    @Environment(EnvType.CLIENT)
    public static Connection connect(InetAddress inetAddress, int i, boolean bl) {
        final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        Class<? extends SocketChannel> class_;
        LazySupplier<? extends EventLoopGroup> lazySupplier;
        if (Epoll.isAvailable() && bl) {
            class_ = EpollSocketChannel.class;
            lazySupplier = EPOLL_NETWORK_GROUP;
        } else {
            class_ = NioSocketChannel.class;
            lazySupplier = NETWORK_GROUP;
        }

        new Bootstrap()
            .group(lazySupplier.get())
            .handler(
                new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel channel) throws Exception {
                        try {
                            channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                        } catch (ChannelException var3) {
                        }

                        channel.pipeline()
                            .addLast("timeout", new ReadTimeoutHandler(30))
                            .addLast("splitter", new SplitterHandler())
                            .addLast("decoder", new PacketDecoder(PacketFlow.CLIENTBOUND))
                            .addLast("prepender", new SizePrepender())
                            .addLast("encoder", new PacketEncoder(PacketFlow.SERVERBOUND))
                            .addLast("packet_handler", connection);
                    }
                }
            )
            .channel(class_)
            .connect(inetAddress, i)
            .syncUninterruptibly();
        return connection;
    }

    @Environment(EnvType.CLIENT)
    public static Connection connectLocal(SocketAddress socketAddress) {
        final Connection connection = new Connection(PacketFlow.CLIENTBOUND);
        new Bootstrap().group(LOCAL_NETWORK_GROUP.get()).handler(new ChannelInitializer<Channel>() {
            @Override
            protected void initChannel(Channel channel) throws Exception {
                channel.pipeline().addLast("packet_handler", connection);
            }
        }).channel(LocalChannel.class).connect(socketAddress).syncUninterruptibly();
        return connection;
    }

    public void setupEncryption(SecretKey secretKey) {
        this.encrypted = true;
        this.channel.pipeline().addBefore("splitter", "decrypt", new PacketDecryptor(EncryptionUtils.crypt(2, secretKey)));
        this.channel.pipeline().addBefore("prepender", "encrypt", new PacketEncryptor(EncryptionUtils.crypt(1, secretKey)));
    }

    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
    }

    @Environment(EnvType.CLIENT)
    public boolean isEncrypted() {
        return this.encrypted;
    }

    public boolean isConnecting() {
        return this.channel == null;
    }

    public PacketHandler getListener() {
        return this.listener;
    }

    public Text getDisconnectReason() {
        return this.disconnectReason;
    }

    public void disableAutoRead() {
        this.channel.config().setAutoRead(false);
    }

    public void setCompressionThreshold(int i) {
        if (i >= 0) {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                ((CompressionDecoder)this.channel.pipeline().get("decompress")).setThreshold(i);
            } else {
                this.channel.pipeline().addBefore("decoder", "decompress", new CompressionDecoder(i));
            }

            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                ((CompressionEncoder)this.channel.pipeline().get("compress")).setThreshold(i);
            } else {
                this.channel.pipeline().addBefore("encoder", "compress", new CompressionEncoder(i));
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

    public void handleDisconnection() {
        if (this.channel != null && !this.channel.isOpen()) {
            if (this.disconnected) {
                LOGGER.warn("handleDisconnection() called twice");
            } else {
                this.disconnected = true;
                if (this.getDisconnectReason() != null) {
                    this.getListener().onDisconnect(this.getDisconnectReason());
                } else if (this.getListener() != null) {
                    this.getListener().onDisconnect(new TranslatableText("multiplayer.disconnect.generic"));
                }
            }
        }
    }

    static class QueuedPacket {
        private final Packet<?> packet;
        private final GenericFutureListener<? extends Future<? super Void>>[] listeners;

        public QueuedPacket(Packet<?> packet, GenericFutureListener<? extends Future<? super Void>>... genericFutureListeners) {
            this.packet = packet;
            this.listeners = genericFutureListeners;
        }
    }
}

