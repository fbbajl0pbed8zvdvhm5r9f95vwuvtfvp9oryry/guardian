package net.minecraft.server.network;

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
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConnectionListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftServer server;
    public volatile boolean open;
    private final List channels = Collections.synchronizedList(new ArrayList());
    private final List connections = Collections.synchronizedList(new ArrayList());
    private final HashMap addresses = new HashMap();
    private NioEventLoopGroup NETWORK_GROUP = new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty IO #%d").setDaemon(true).build());

    public ConnectionListener(MinecraftServer var1) {
        this.server = var1;
        this.open = true;
    }

    public void bind(InetAddress var1, int var2) {
        synchronized (this.channels) {
            this.channels
                .add(
                    new ServerBootstrap()
                        .channel(NioServerSocketChannel.class)
                        .childHandler(new ConnectionListener__6137135(this))
                        .group(this.NETWORK_GROUP)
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
                .childHandler(new ConnectionListener__0161546(this))
                .group(this.NETWORK_GROUP)
                .localAddress(LocalAddress.ANY)
                .bind()
                .syncUninterruptibly();
            this.channels.add(var1);
        }

        return var1.channel().localAddress();
    }

    public void close() {
        this.open = false;

        for (ChannelFuture var2 : this.channels) {
            var2.channel().close().syncUninterruptibly();
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator var2 = this.connections.iterator();

            while (var2.hasNext()) {
                Connection var3 = (Connection)var2.next();
                if (!var3.isConnected()) {
                    var2.remove();
                    if (var3.getDisconnectReason() != null) {
                        var3.getListener().onDisconnect(var3.getDisconnectReason());
                    } else if (var3.getListener() != null) {
                        var3.getListener().onDisconnect(new LiteralText("Disconnected"));
                    }
                } else {
                    try {
                        var3.tick();
                    } catch (Exception var8) {
                        if (var3.isLocal()) {
                            CrashReport var10 = CrashReport.of(var8, "Ticking memory connection");
                            CrashReportCategory var6 = var10.addCategory("Ticking connection");
                            var6.add("Connection", new ConnectionListener__6004457(this, var3));
                            throw new CrashException(var10);
                        }

                        LOGGER.warn("Failed to handle packet for " + var3.getAddress(), var8);
                        LiteralText var5 = new LiteralText("Internal server error");
                        var3.send(new DisconnectS2CPacket(var5), new ConnectionListener__9218552(this, var3, var5));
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

