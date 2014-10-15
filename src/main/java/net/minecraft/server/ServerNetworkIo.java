package net.minecraft.server;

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
import net.minecraft.class_4944;
import net.minecraft.class_4945;
import net.minecraft.class_4946;
import net.minecraft.class_4947;
import net.minecraft.class_4948;
import net.minecraft.class_4949;
import net.minecraft.class_4950;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.text.LiteralText;
import net.minecraft.util.Lazy;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportSection;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerNetworkIo {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final Lazy DEFAULT_CHANNEL = new class_4944();
    public static final Lazy EPOLL_CHANNEL = new class_4945();
    public static final Lazy LOCAL_CHANNEL = new class_4946();
    private final MinecraftServer server;
    public volatile boolean active;
    private final List channels = Collections.synchronizedList(Lists.newArrayList());
    private final List connections = Collections.synchronizedList(Lists.newArrayList());

    public ServerNetworkIo(MinecraftServer var1) {
        this.server = var1;
        this.active = true;
    }

    public void bind(InetAddress var1, int var2) {
        synchronized (this.channels) {
            Class<EpollServerSocketChannel> var4;
            Lazy var5;
            if (Epoll.isAvailable() && this.server.isUsingNativeTransport()) {
                var4 = EpollServerSocketChannel.class;
                var5 = EPOLL_CHANNEL;
                LOGGER.info("Using epoll channel type");
            } else {
                var4 = NioServerSocketChannel.class;
                var5 = DEFAULT_CHANNEL;
                LOGGER.info("Using default channel type");
            }

            this.channels
                .add(
                    new ServerBootstrap()
                        .channel(var4)
                        .childHandler(new class_4947(this))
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
                .childHandler(new class_4948(this))
                .group((EventLoopGroup)DEFAULT_CHANNEL.get())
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
                ClientConnection var3 = (ClientConnection)var2.next();
                if (!var3.hasChannel()) {
                    if (!var3.isOpen()) {
                        var2.remove();
                        var3.handleDisconnection();
                    } else {
                        try {
                            var3.tick();
                        } catch (Exception var8) {
                            if (var3.isLocal()) {
                                CrashReport var10 = CrashReport.create(var8, "Ticking memory connection");
                                CrashReportSection var6 = var10.addElement("Ticking connection");
                                var6.add("Connection", new class_4949(this, var3));
                                throw new CrashException(var10);
                            }

                            LOGGER.warn("Failed to handle packet for " + var3.getAddress(), var8);
                            LiteralText var5 = new LiteralText("Internal server error");
                            var3.send(new DisconnectS2CPacket(var5), new class_4950(this, var3, var5));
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

