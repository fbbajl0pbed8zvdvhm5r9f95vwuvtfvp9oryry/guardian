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
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class Connection extends SimpleChannelInboundHandler {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Marker MARKER_NETWORK = MarkerManager.getMarker("NETWORK");
    public static final Marker MARKER_NETWORK_PACKETS = MarkerManager.getMarker("NETWORK_PACKETS", MARKER_NETWORK);
    public static final AttributeKey PROTOCOL = new AttributeKey("protocol");
    public static final AttributeKey RECEIVABLE_PACKETS = new AttributeKey("receivable_packets");
    public static final AttributeKey SENDABLE_PACKETS = new AttributeKey("sendable_packets");
    public static final NioEventLoopGroup NETWORK_GROUP = new NioEventLoopGroup(
        0, new ThreadFactoryBuilder().setNameFormat("Netty Client IO #%d").setDaemon(true).build()
    );
    private final boolean isClient;
    private final Queue readQueue = Queues.newConcurrentLinkedQueue();
    private final Queue sendQueue = Queues.newConcurrentLinkedQueue();
    private Channel channel;
    private SocketAddress address;
    private PacketHandler listener;
    private NetworkProtocol protocol;
    private Text disconnectReason;

    public Connection(boolean var1) {
        this.isClient = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        this.channel = var1.channel();
        this.address = this.channel.remoteAddress();
        this.setProtocol(NetworkProtocol.HANDSHAKE);
    }

    public void setProtocol(NetworkProtocol var1) {
        this.protocol = this.channel.<NetworkProtocol>attr(PROTOCOL).getAndSet(var1);
        this.channel.<BiMap>attr(RECEIVABLE_PACKETS).set(var1.getIncomingPackets(this.isClient));
        this.channel.<BiMap>attr(SENDABLE_PACKETS).set(var1.getOutgoingPackets(this.isClient));
        this.channel.config().setAutoRead(true);
        LOGGER.debug("Enabled auto read");
    }

    @Override
    public void channelInactive(ChannelHandlerContext var1) {
        this.disconnect(new TranslatableText("disconnect.endOfStream"));
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        this.disconnect(new TranslatableText("disconnect.genericReason", "Internal Exception: " + var2));
    }

    protected void channelRead0(ChannelHandlerContext var1, Packet var2) {
        if (this.channel.isOpen()) {
            if (var2.canBeHandledOffMainThread()) {
                var2.handle(this.listener);
            } else {
                this.readQueue.add(var2);
            }
        }
    }

    public void setListener(PacketHandler var1) {
        Validate.notNull(var1, "packetListener");
        LOGGER.debug("Set listener of {} to {}", this, var1);
        this.listener = var1;
    }

    public void send(Packet var1, GenericFutureListener... var2) {
        if (this.channel != null && this.channel.isOpen()) {
            this.flushQueue();
            this.doSend(var1, var2);
        } else {
            this.sendQueue.add(new Connection__QueuedPacket(var1, var2));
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

            this.channel.writeAndFlush(var1).addListeners(var2).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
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
        NetworkProtocol var1 = this.channel.<NetworkProtocol>attr(PROTOCOL).get();
        if (this.protocol != var1) {
            if (this.protocol != null) {
                this.listener.changeProtocol(this.protocol, var1);
            }

            this.protocol = var1;
        }

        if (this.listener != null) {
            for (int var2 = 1000; !this.readQueue.isEmpty() && var2 >= 0; var2--) {
                Packet var3 = (Packet)this.readQueue.poll();

                try {
                    var3.handle(this.listener);
                } catch (Throwable var7) {
                    CrashReport var5 = CrashReport.of(var7, "Handling packet");
                    CrashReportCategory var6 = var5.addCategory("Packet information");
                    var6.add("Packet name", var3.toString());
                    var6.add("Packet debug", var3.asString());
                    throw new CrashException(var5);
                }
            }

            this.listener.tick();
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
    public static Connection connect(InetAddress var0, int var1) {
        Connection var2 = new Connection(true);
        new Bootstrap().group(NETWORK_GROUP).handler(new Connection__01284321(var2)).channel(NioSocketChannel.class).connect(var0, var1).syncUninterruptibly();
        return var2;
    }

    @Environment(EnvType.CLIENT)
    public static Connection connectLocal(SocketAddress var0) {
        Connection var1 = new Connection(true);
        new Bootstrap().group(NETWORK_GROUP).handler(new Connection__71639194(var1)).channel(LocalChannel.class).connect(var0).syncUninterruptibly();
        return var1;
    }

    public void setupEncryption(SecretKey var1) {
        this.channel.pipeline().addBefore("splitter", "decrypt", new PacketDecryptor(EncryptionUtils.crypt(2, var1)));
        this.channel.pipeline().addBefore("prepender", "encrypt", new PacketEncryptor(EncryptionUtils.crypt(1, var1)));
    }

    public boolean isConnected() {
        return this.channel != null && this.channel.isOpen();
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
}

