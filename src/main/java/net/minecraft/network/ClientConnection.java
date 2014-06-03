package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.Queues;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.Bootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.local.LocalChannel;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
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
import net.minecraft.class_1968;
import net.minecraft.client.class_1959;
import net.minecraft.client.class_1960;
import net.minecraft.network.encryption.PacketDecryptor;
import net.minecraft.network.encryption.PacketEncryptor;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class ClientConnection extends SimpleChannelInboundHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER_NETWORK = MarkerManager.getMarker("NETWORK");
    public static final Marker MARKER_NETWORK_PACKETS = MarkerManager.getMarker("NETWORK_PACKETS", MARKER_NETWORK);
    public static final Marker field_8420 = MarkerManager.getMarker("NETWORK_STAT", MARKER_NETWORK);
    public static final AttributeKey ATTR_KEY_PROTOCOL = new AttributeKey("protocol");
    public static final AttributeKey ATTR_RECEIVABLE_PACKETS = new AttributeKey("receivable_packets");
    public static final AttributeKey ATTR_SENDABLE_PACKETS = new AttributeKey("sendable_packets");
    public static final NioEventLoopGroup field_8424 = new NioEventLoopGroup(
        0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build()
    );
    public static final class_1968 field_8425 = new class_1968();
    private final boolean isClient;
    private final Queue field_8428 = Queues.newConcurrentLinkedQueue();
    private final Queue packetQueue = Queues.newConcurrentLinkedQueue();
    private Channel channel;
    private SocketAddress address;
    private PacketListener packetListener;
    private NetworkState state;
    private Text disconnectReason;
    private boolean encrypted;

    public ClientConnection(boolean var1) {
        this.isClient = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        this.channel = var1.channel();
        this.address = this.channel.remoteAddress();
        this.setState(NetworkState.HANDSHAKING);
    }

    public void setState(NetworkState var1) {
        this.state = this.channel.<NetworkState>attr(ATTR_KEY_PROTOCOL).getAndSet(var1);
        this.channel.<BiMap>attr(ATTR_RECEIVABLE_PACKETS).set(var1.getReceivablePackets(this.isClient));
        this.channel.<BiMap>attr(ATTR_SENDABLE_PACKETS).set(var1.getSendablePackets(this.isClient));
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
            if (var2.method_7533()) {
                var2.apply(this.packetListener);
            } else {
                this.field_8428.add(var2);
            }
        }
    }

    public void setPacketListener(PacketListener var1) {
        Validate.notNull(var1, "packetListener");
        LOGGER.debug("Set listener of {} to {}", this, var1);
        this.packetListener = var1;
    }

    public void send(Packet var1, GenericFutureListener... var2) {
        if (this.channel != null && this.channel.isOpen()) {
            this.sendQueuedPackets();
            this.sendImmediately(var1, var2);
        } else {
            this.packetQueue.add(new QueuedPacket(var1, var2));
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

            this.channel.writeAndFlush(var1).addListeners(var2).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
        } else {
            this.channel.eventLoop().execute(new PacketTask(this, var3, var4, var1, var2));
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
        NetworkState var1 = this.channel.<NetworkState>attr(ATTR_KEY_PROTOCOL).get();
        if (this.state != var1) {
            if (this.state != null) {
                this.packetListener.switchNetworkState(this.state, var1);
            }

            this.state = var1;
        }

        if (this.packetListener != null) {
            for (int var2 = 1000; !this.field_8428.isEmpty() && var2 >= 0; var2--) {
                Packet var3 = (Packet)this.field_8428.poll();
                var3.apply(this.packetListener);
            }

            this.packetListener.tick();
        }

        this.channel.flush();
    }

    public SocketAddress getAddress() {
        return this.address;
    }

    public void disconnect(Text var1) {
        if (this.channel.isOpen()) {
            this.channel.close();
            this.disconnectReason = var1;
        }
    }

    public boolean isLocal() {
        return this.channel instanceof LocalChannel || this.channel instanceof LocalServerChannel;
    }

    @Environment(EnvType.CLIENT)
    public static ClientConnection connect(InetAddress var0, int var1) {
        ClientConnection var2 = new ClientConnection(true);
        new Bootstrap().group(field_8424).handler(new class_1959(var2)).channel(NioSocketChannel.class).connect(var0, var1).syncUninterruptibly();
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public static ClientConnection connectLocal(SocketAddress var0) {
        ClientConnection var1 = new ClientConnection(true);
        new Bootstrap().group(field_8424).handler(new class_1960(var1)).channel(LocalChannel.class).connect(var0).syncUninterruptibly();
        return var1;
    }

    public void setupEncryption(SecretKey var1) {
        this.channel.pipeline().addBefore("splitter", "decrypt", new PacketDecryptor(NetworkEncryptionUtils.cipherFromKey(2, var1)));
        this.channel.pipeline().addBefore("prepender", "encrypt", new PacketEncryptor(NetworkEncryptionUtils.cipherFromKey(1, var1)));
        this.encrypted = true;
    }

    public boolean isOpen() {
        return this.channel != null && this.channel.isOpen();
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
}

