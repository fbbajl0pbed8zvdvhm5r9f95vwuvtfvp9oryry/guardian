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
import net.minecraft.class_4883;
import net.minecraft.class_4884;
import net.minecraft.class_4885;
import net.minecraft.class_4886;
import net.minecraft.class_4887;
import net.minecraft.class_4888;
import net.minecraft.network.encryption.PacketDecryptor;
import net.minecraft.network.encryption.PacketEncryptor;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Lazy;
import net.minecraft.util.Tickable;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class ClientConnection extends SimpleChannelInboundHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER_NETWORK = MarkerManager.getMarker("NETWORK");
    public static final Marker MARKER_NETWORK_PACKETS = MarkerManager.getMarker("NETWORK_PACKETS", MARKER_NETWORK);
    public static final AttributeKey ATTR_KEY_PROTOCOL = AttributeKey.valueOf("protocol");
    public static final Lazy field_11553 = new class_4883();
    public static final Lazy field_11554 = new class_4884();
    public static final Lazy field_11555 = new class_4885();
    private final NetworkSide side;
    private final Queue packetQueue = Queues.newConcurrentLinkedQueue();
    private Channel channel;
    private SocketAddress address;
    private PacketListener packetListener;
    private Text disconnectReason;
    private boolean encrypted;
    private boolean disconnected;

    public ClientConnection(NetworkSide var1) {
        this.side = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        this.channel = var1.channel();
        this.address = this.channel.remoteAddress();

        try {
            this.setState(NetworkState.HANDSHAKING);
        } catch (Throwable var3) {
            LOGGER.fatal(var3);
        }
    }

    public void setState(NetworkState var1) {
        this.channel.<NetworkState>attr(ATTR_KEY_PROTOCOL).set(var1);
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
                var2.apply(this.packetListener);
            } catch (OffThreadException var4) {
            }
        }
    }

    public void setPacketListener(PacketListener var1) {
        Validate.notNull(var1, "packetListener");
        LOGGER.debug("Set listener of {} to {}", this, var1);
        this.packetListener = var1;
    }

    public void send(Packet var1) {
        if (this.isOpen()) {
            this.sendQueuedPackets();
            this.sendImmediately(var1, null);
        } else {
            this.packetQueue.add(new QueuedPacket(var1, null));
        }
    }

    public void send(Packet var1, GenericFutureListener var2, GenericFutureListener... var3) {
        if (this.isOpen()) {
            this.sendQueuedPackets();
            this.sendImmediately(var1, ArrayUtils.add(var3, 0, var2));
        } else {
            this.packetQueue.add(new QueuedPacket(var1, ArrayUtils.add(var3, 0, var2)));
        }
    }

    private void sendImmediately(Packet var1, GenericFutureListener[] var2) {
        NetworkState var3 = NetworkState.getPacketHandlerState(var1);
        NetworkState var4 = this.channel.<NetworkState>attr(ATTR_KEY_PROTOCOL).get();
        if (var4 != var3) {
            LOGGER.debug("Disabled auto read");
            this.channel.config().setAutoRead(false);
        }

        if (this.channel.eventLoop().inEventLoop()) {
            if (var3 != var4) {
                this.setState(var3);
            }

            ChannelFuture var5 = this.channel.writeAndFlush(var1);
            if (var2 != null) {
                var5.addListeners(var2);
            }

            var5.addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        } else {
            this.channel.eventLoop().execute(new class_4886(this, var3, var4, var1, var2));
        }
    }

    private void sendQueuedPackets() {
        if (this.channel != null && this.channel.isOpen()) {
            while (!this.packetQueue.isEmpty()) {
                QueuedPacket var1 = (QueuedPacket)this.packetQueue.poll();
                this.sendImmediately(QueuedPacket.method_7408(var1), QueuedPacket.method_7409(var1));
            }
        }
    }

    public void tick() {
        this.sendQueuedPackets();
        if (this.packetListener instanceof Tickable) {
            ((Tickable)this.packetListener).tick();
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
    public static ClientConnection connect(InetAddress var0, int var1, boolean var2) {
        ClientConnection var3 = new ClientConnection(NetworkSide.CLIENTBOUND);
        Class<EpollSocketChannel> var4;
        Lazy var5;
        if (Epoll.isAvailable() && var2) {
            var4 = EpollSocketChannel.class;
            var5 = field_11554;
        } else {
            var4 = NioSocketChannel.class;
            var5 = field_11553;
        }

        new Bootstrap().group((EventLoopGroup)var5.get()).handler(new class_4887(var3)).channel(var4).connect(var0, var1).syncUninterruptibly();
        return var3;
    }

    @Environment(EnvType.CLIENT)
    public static ClientConnection connectLocal(SocketAddress var0) {
        ClientConnection var1 = new ClientConnection(NetworkSide.CLIENTBOUND);
        new Bootstrap().group((EventLoopGroup)field_11555.get()).handler(new class_4888(var1)).channel(LocalChannel.class).connect(var0).syncUninterruptibly();
        return var1;
    }

    public void setupEncryption(SecretKey var1) {
        this.encrypted = true;
        this.channel.pipeline().addBefore("splitter", "decrypt", new PacketDecryptor(NetworkEncryptionUtils.cipherFromKey(2, var1)));
        this.channel.pipeline().addBefore("prepender", "encrypt", new PacketEncryptor(NetworkEncryptionUtils.cipherFromKey(1, var1)));
    }

    public boolean isOpen() {
        return this.channel != null && this.channel.isOpen();
    }

    @Environment(EnvType.CLIENT)
    public boolean isEncrypted() {
        return this.encrypted;
    }

    public boolean hasChannel() {
        return this.channel == null;
    }

    public PacketListener getPacketListener() {
        return this.packetListener;
    }

    public Text getDisconnectReason() {
        return this.disconnectReason;
    }

    public void disableAutoRead() {
        this.channel.config().setAutoRead(false);
    }

    public void setCompressionThreshold(int var1) {
        if (var1 >= 0) {
            if (this.channel.pipeline().get("decompress") instanceof PacketInflater) {
                ((PacketInflater)this.channel.pipeline().get("decompress")).setCompressionThreshold(var1);
            } else {
                this.channel.pipeline().addBefore("decoder", "decompress", new PacketInflater(var1));
            }

            if (this.channel.pipeline().get("compress") instanceof PacketDeflater) {
                ((PacketDeflater)this.channel.pipeline().get("decompress")).setCompressionThreshold(var1);
            } else {
                this.channel.pipeline().addBefore("encoder", "compress", new PacketDeflater(var1));
            }
        } else {
            if (this.channel.pipeline().get("decompress") instanceof PacketInflater) {
                this.channel.pipeline().remove("decompress");
            }

            if (this.channel.pipeline().get("compress") instanceof PacketDeflater) {
                this.channel.pipeline().remove("compress");
            }
        }
    }

    public void handleDisconnection() {
        if (this.channel != null && !this.channel.isOpen()) {
            if (!this.disconnected) {
                this.disconnected = true;
                if (this.getDisconnectReason() != null) {
                    this.getPacketListener().onDisconnected(this.getDisconnectReason());
                } else if (this.getPacketListener() != null) {
                    this.getPacketListener().onDisconnected(new LiteralText("Disconnected"));
                }
            } else {
                LOGGER.warn("handleDisconnection() called twice");
            }
        }
    }
}

