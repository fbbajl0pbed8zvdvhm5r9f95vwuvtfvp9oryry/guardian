package net.minecraft.server.network;

import com.google.common.collect.Lists;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.LiteralText;
import net.minecraft.util.LazySupplier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConnectionListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LazySupplier NETWORK_GROUP = new ConnectionListener__71375587();
    public static final LazySupplier EPOLL_EVENT_LOOP_GROUP = new ConnectionListener__75240841();
    public static final LazySupplier LOCAL_NETWORK_GROUP = new ConnectionListener__71807764();
    private final MinecraftServer server;
    public volatile boolean open;
    private final List channels = Collections.synchronizedList(Lists.newArrayList());
    private final List connections = Collections.synchronizedList(Lists.newArrayList());

    public ConnectionListener(MinecraftServer var1) {
        this.server = var1;
        this.open = true;
    }

    public void bind(InetAddress var1, int var2) {
        synchronized (this.channels) {
            Class<EpollServerSocketChannel> var4;
            LazySupplier var5;
            if (Epoll.isAvailable() && this.server.useNativeTransport()) {
                var4 = EpollServerSocketChannel.class;
                var5 = EPOLL_EVENT_LOOP_GROUP;
                LOGGER.info("Using epoll channel type");
            } else {
                var4 = NioServerSocketChannel.class;
                var5 = NETWORK_GROUP;
                LOGGER.info("Using default channel type");
            }

            this.channels
                .add(
                    new ServerBootstrap()
                        .channel(var4)
                        .childHandler(new ConnectionListener__40061135(this))
                        .group((EventLoopGroup)var5.get())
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
                .childHandler(new ConnectionListener__20655083(this))
                .group((EventLoopGroup)NETWORK_GROUP.get())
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
            try {
                var2.channel().close().sync();
            } catch (InterruptedException var4) {
                LOGGER.error("Interrupted whilst closing channel");
            }
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator var2 = this.connections.iterator();

            while (var2.hasNext()) {
                Connection var3 = (Connection)var2.next();
                if (!var3.isConnecting()) {
                    if (!var3.isConnected()) {
                        var2.remove();
                        var3.handleDisconnection();
                    } else {
                        try {
                            var3.tick();
                        } catch (Exception var8) {
                            if (var3.isLocal()) {
                                CrashReport var10 = CrashReport.of(var8, "Ticking memory connection");
                                CrashReportCategory var6 = var10.addCategory("Ticking connection");
                                var6.add("Connection", new ConnectionListener__43252897(this, var3));
                                throw new CrashException(var10);
                            }

                            LOGGER.warn("Failed to handle packet for " + var3.getAddress(), var8);
                            LiteralText var5 = new LiteralText("Internal server error");
                            var3.send(new DisconnectS2CPacket(var5), new ConnectionListener__59430194(this, var3, var5));
                            var3.disableAutoRead();
                        }
                    }
                }
            }
        }
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

