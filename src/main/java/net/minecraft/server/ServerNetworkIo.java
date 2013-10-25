package net.minecraft.server;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2104;
import net.minecraft.class_2106;
import net.minecraft.client.class_2105;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import net.minecraft.util.crash.provider.ConnectionProvider;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerNetworkIo {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final NioEventLoopGroup field_8904 = new NioEventLoopGroup(
        0, new ThreadFactoryBuilder().setNameFormat("Netty IO #%d").setDaemon(true).build()
    );
    private final MinecraftServer server;
    public volatile boolean active;
    private final List channels = Collections.synchronizedList(new ArrayList());
    private final List connections = Collections.synchronizedList(new ArrayList());

    public ServerNetworkIo(MinecraftServer var1) {
        this.server = var1;
        this.active = true;
    }

    public void bind(InetAddress var1, int var2) {
        synchronized (this.channels) {
            this.channels
                .add(
                    new ServerBootstrap()
                        .channel(NioServerSocketChannel.class)
                        .childHandler(new class_2104(this))
                        .group(field_8904)
                        .localAddress(var1, var2)
                        .bind()
                        .syncUninterruptibly()
                );
        }
    }

    @Environment(EnvType.CLIENT)
    public SocketAddress bindLocal() {
        ChannelFuture var1;
        synchronized (this.channels) {
            var1 = new ServerBootstrap()
                .channel(LocalServerChannel.class)
                .childHandler(new class_2105(this))
                .group(field_8904)
                .localAddress(LocalAddress.ANY)
                .bind()
                .syncUninterruptibly();
            this.channels.add(var1);
        }

        return var1.channel().localAddress();
    }

    public void stop() {
        this.active = false;

        for (ChannelFuture var2 : this.channels) {
            var2.channel().close().syncUninterruptibly();
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator var2 = this.connections.iterator();

            while (var2.hasNext()) {
                ClientConnection var3 = (ClientConnection)var2.next();
                if (!var3.isOpen()) {
                    var2.remove();
                    if (var3.getDisconnectReason() != null) {
                        var3.getPacketListener().onDisconnected(var3.getDisconnectReason());
                    } else if (var3.getPacketListener() != null) {
                        var3.getPacketListener().onDisconnected(new LiteralText("Disconnected"));
                    }
                } else {
                    try {
                        var3.tick();
                    } catch (Exception var8) {
                        if (var3.isLocal()) {
                            CrashReport var10 = CrashReport.create(var8, "Ticking memory connection");
                            CrashReportSection var6 = var10.addElement("Ticking connection");
                            var6.add("Connection", new ConnectionProvider(this, var3));
                            throw new CrashException(var10);
                        }

                        LOGGER.warn("Failed to handle packet for " + var3.getAddress(), var8);
                        LiteralText var5 = new LiteralText("Internal server error");
                        var3.send(new DisconnectS2CPacket(var5), new class_2106(this, var3, var5));
                        var3.disableAutoRead();
                    }
                }
            }
        }
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

