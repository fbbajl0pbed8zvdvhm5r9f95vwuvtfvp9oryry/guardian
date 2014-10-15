package net.minecraft.network;

import com.google.common.collect.Queues;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollSocketChannel;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.timeout.TimeoutException;
import io.netty.util.AttributeKey;
import io.netty.util.concurrent.GenericFutureListener;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Queue;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.network.encryption.PacketDecryptor;
import net.minecraft.network.encryption.PacketEncryptor;
import net.minecraft.network.handler.PacketHandler;
import net.minecraft.network.packet.Packet;
import net.minecraft.text.LiteralText;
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

public class Connection extends SimpleChannelInboundHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER_NETWORK = MarkerManager.getMarker("NETWORK");
    public static final Marker MARKER_NETWORK_PACKETS = MarkerManager.getMarker("NETWORK_PACKETS", MARKER_NETWORK);
    public static final AttributeKey PROTOCOL = AttributeKey.valueOf("protocol");
    public static final LazySupplier NETWORK_GROUP = new Connection__46881599();
    public static final LazySupplier EPOLL_NETWORK_GROUP = new Connection__86470610();
    public static final LazySupplier LOCAL_NETWORK_GROUP = new Connection__25289945();
    private final PacketFlow flow;
    private final Queue sendQueue = Queues.newConcurrentLinkedQueue();
    private Channel channel;
    private SocketAddress address;
    private PacketHandler listener;
    private Text disconnectReason;
    private boolean encrypted;
    private boolean disconnected;

    public Connection(PacketFlow var1) {
        this.flow = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        this.channel = var1.channel();
        this.address = this.channel.remoteAddress();

        try {
            this.setProtocol(NetworkProtocol.HANDSHAKE);
        } catch (Throwable var3) {
            LOGGER.fatal(var3);
        }
    }

    public void setProtocol(NetworkProtocol var1) {
        this.channel.<NetworkProtocol>attr(PROTOCOL).set(var1);
        this.channel.config().setAutoRead(true);
        LOGGER.debug("Enabled auto read");
    }

    @Override
    public void channelInactive(ChannelHandlerContext var1) {
        this.disconnect(new TranslatableText("disconnect.endOfStream"));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        TranslatableText var3;
        if (var2 instanceof TimeoutException) {
            var3 = new TranslatableText("disconnect.timeout");
        } else {
            var3 = new TranslatableText("disconnect.genericReason", "Internal Exception: " + var2);
        }

        this.disconnect(var3);
    }

    protected void channelRead0(ChannelHandlerContext var1, Packet var2) {
        if (this.channel.isOpen()) {
            try {
                var2.handle(this.listener);
            } catch (DifferentThreadException var4) {
            }
        }
    }

    public void setListener(PacketHandler var1) {
        Validate.notNull(var1, "packetListener");
        LOGGER.debug("Set listener of {} to {}", this, var1);
        this.listener = var1;
    }

    public void send(Packet var1) {
        if (this.isConnected()) {
            this.flushQueue();
            this.doSend(var1, null);
        } else {
            this.sendQueue.add(new Connection__QueuedPacket(var1, null));
        }
    }

    public void send(Packet var1, GenericFutureListener var2, GenericFutureListener... var3) {
        if (this.isConnected()) {
            this.flushQueue();
            this.doSend(var1, ArrayUtils.add(var3, 0, var2));
        } else {
            this.sendQueue.add(new Connection__QueuedPacket(var1, ArrayUtils.add(var3, 0, var2)));
        }
    }

    private void doSend(Packet var1, GenericFutureListener[] var2) {
        NetworkProtocol var3 = NetworkProtocol.byPacket(var1);
        NetworkProtocol var4 = this.channel.<NetworkProtocol>attr(PROTOCOL).get();
        if (var4 != var3) {
            LOGGER.debug("Disabled auto read");
            this.channel.config().setAutoRead(false);
        }

        if (this.channel.eventLoop().inEventLoop()) {
            if (var3 != var4) {
                this.setProtocol(var3);
            }

            ChannelFuture var5 = this.channel.writeAndFlush(var1);
            if (var2 != null) {
                var5.addListeners(var2);
            }

            var5.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        } else {
            this.channel.eventLoop().execute(new Connection__99940410(this, var3, var4, var1, var2));
        }
    }

    private void flushQueue() {
        if (this.channel != null && this.channel.isOpen()) {
            while (!this.sendQueue.isEmpty()) {
                Connection__QueuedPacket var1 = (Connection__QueuedPacket)this.sendQueue.poll();
                this.doSend(Connection__QueuedPacket.getPacket(var1), Connection__QueuedPacket.getListeners(var1));
            }
        }
    }

    public void tick() {
        this.flushQueue();
        if (this.listener instanceof Tickable) {
            ((Tickable)this.listener).tick();
        }

        this.channel.flush();
    }

    public SocketAddress getAddress() {
        return this.address;
    }

    public void disconnect(Text var1) {
        if (this.channel.isOpen()) {
            this.channel.close().awaitUninterruptibly();
            this.disconnectReason = var1;
        }
    }

    public boolean isLocal() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }

    @Environment(EnvType.CLIENT)
    public static Connection connect(InetAddress var0, int var1, boolean var2) {
        Connection var3 = new Connection(PacketFlow.CLIENTBOUND);
        Class<EpollSocketChannel> var4;
        LazySupplier var5;
        if (Epoll.isAvailable() && var2) {
            var4 = EpollSocketChannel.class;
            var5 = EPOLL_NETWORK_GROUP;
        } else {
            var4 = NioSocketChannel.class;
            var5 = NETWORK_GROUP;
        }

        new Bootstrap().group((EventLoopGroup)var5.get()).handler(new Connection__01284321(var3)).channel(var4).connect(var0, var1).syncUninterruptibly();
        return var3;
    }

    @Environment(EnvType.CLIENT)
    public static Connection connectLocal(SocketAddress var0) {
        Connection var1 = new Connection(PacketFlow.CLIENTBOUND);
        new Bootstrap()
            .group((EventLoopGroup)LOCAL_NETWORK_GROUP.get())
            .handler(new Connection__71639194(var1))
            .channel(LocalChannel.class)
            .connect(var0)
            .syncUninterruptibly();
        return var1;
    }

    public void setupEncryption(SecretKey var1) {
        this.encrypted = true;
        this.channel.pipeline().addBefore("splitter", "decrypt", new PacketDecryptor(EncryptionUtils.crypt(2, var1)));
        this.channel.pipeline().addBefore("prepender", "encrypt", new PacketEncryptor(EncryptionUtils.crypt(1, var1)));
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

    public void setCompressionThreshold(int var1) {
        if (var1 >= 0) {
            if (this.channel.pipeline().get("decompress") instanceof CompressionDecoder) {
                ((CompressionDecoder)this.channel.pipeline().get("decompress")).setThreshold(var1);
            } else {
                this.channel.pipeline().addBefore("decoder", "decompress", new CompressionDecoder(var1));
            }

            if (this.channel.pipeline().get("compress") instanceof CompressionEncoder) {
                ((CompressionEncoder)this.channel.pipeline().get("decompress")).setThreshold(var1);
            } else {
                this.channel.pipeline().addBefore("encoder", "compress", new CompressionEncoder(var1));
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
            if (!this.disconnected) {
                this.disconnected = true;
                if (this.getDisconnectReason() != null) {
                    this.getListener().onDisconnect(this.getDisconnectReason());
                } else if (this.getListener() != null) {
                    this.getListener().onDisconnect(new LiteralText("Disconnected"));
                }
            } else {
                LOGGER.warn("handleDisconnection() called twice");
            }
        }
    }
}

