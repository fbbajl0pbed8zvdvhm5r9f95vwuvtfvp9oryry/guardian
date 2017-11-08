package net.minecraft.server.network;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalEventLoopGroup;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.ServerSocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.PacketFlow;
import net.minecraft.network.SizePrepender;
import net.minecraft.network.SplitterHandler;
import net.minecraft.network.packet.s2c.play.DisconnectS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.handler.LocalHandshakeNetworkHandler;
import net.minecraft.server.network.handler.RemoteHandshakeNetworkHandler;
import net.minecraft.text.LiteralText;
import net.minecraft.util.LazySupplier;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.crash.CrashReportDetail;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConnectionListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LazySupplier<NioEventLoopGroup> NETWORK_GROUP = new LazySupplier<NioEventLoopGroup>() {
        protected NioEventLoopGroup load() {
            return new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Server IO #%d").setDaemon(true).build());
        }
    };
    public static final LazySupplier<EpollEventLoopGroup> EPOLL_EVENT_LOOP_GROUP = new LazySupplier<EpollEventLoopGroup>() {
        protected EpollEventLoopGroup load() {
            return new EpollEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).build());
        }
    };
    public static final LazySupplier<LocalEventLoopGroup> LOCAL_NETWORK_GROUP = new LazySupplier<LocalEventLoopGroup>() {
        protected LocalEventLoopGroup load() {
            return new LocalEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Netty Local Server IO #%d").setDaemon(true).build());
        }
    };
    private final MinecraftServer server;
    public volatile boolean open;
    private final List<ChannelFuture> channels = Collections.synchronizedList(Lists.newArrayList());
    private final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

    public ConnectionListener(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        this.open = true;
    }

    public void bind(@Nullable InetAddress inetAddress, int i) throws IOException {
        synchronized (this.channels) {
            Class<? extends ServerSocketChannel> class_;
            LazySupplier<? extends EventLoopGroup> lazySupplier;
            if (Epoll.isAvailable() && this.server.useNativeTransport()) {
                class_ = EpollServerSocketChannel.class;
                lazySupplier = EPOLL_EVENT_LOOP_GROUP;
                LOGGER.info("Using epoll channel type");
            } else {
                class_ = NioServerSocketChannel.class;
                lazySupplier = NETWORK_GROUP;
                LOGGER.info("Using default channel type");
            }

            this.channels
                .add(
                    new ServerBootstrap()
                        .channel(class_)
                        .childHandler(
                            new ChannelInitializer<Channel>() {
                                @Override
                                protected void initChannel(Channel channel) throws Exception {
                                    try {
                                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                                    } catch (ChannelException var3) {
                                    }

                                    channel.pipeline()
                                        .addLast("timeout", new ReadTimeoutHandler(30))
                                        .addLast("legacy_query", new LegacyQueryHandler(ConnectionListener.this))
                                        .addLast("splitter", new SplitterHandler())
                                        .addLast("decoder", new PacketDecoder(PacketFlow.SERVERBOUND))
                                        .addLast("prepender", new SizePrepender())
                                        .addLast("encoder", new PacketEncoder(PacketFlow.CLIENTBOUND));
                                    Connection connection = new Connection(PacketFlow.SERVERBOUND);
                                    ConnectionListener.this.connections.add(connection);
                                    channel.pipeline().addLast("packet_handler", connection);
                                    connection.setListener(new RemoteHandshakeNetworkHandler(ConnectionListener.this.server, connection));
                                }
                            }
                        )
                        .group(lazySupplier.get())
                        .localAddress(inetAddress, i)
                        .bind()
                        .syncUninterruptibly()
                );
        }
    }

    @Environment(EnvType.CLIENT)
    public SocketAddress bindLocal() {
        ChannelFuture channelFuture;
        synchronized (this.channels) {
            channelFuture = new ServerBootstrap().channel(LocalServerChannel.class).childHandler(new ChannelInitializer<Channel>() {
                @Override
                protected void initChannel(Channel channel) throws Exception {
                    Connection connection = new Connection(PacketFlow.SERVERBOUND);
                    connection.setListener(new LocalHandshakeNetworkHandler(ConnectionListener.this.server, connection));
                    ConnectionListener.this.connections.add(connection);
                    channel.pipeline().addLast("packet_handler", connection);
                }
            }).group(NETWORK_GROUP.get()).localAddress(LocalAddress.ANY).bind().syncUninterruptibly();
            this.channels.add(channelFuture);
        }

        return channelFuture.channel().localAddress();
    }

    public void close() {
        this.open = false;

        for (ChannelFuture channelFuture : this.channels) {
            try {
                channelFuture.channel().close().sync();
            } catch (InterruptedException interruptedException) {
                LOGGER.error("Interrupted whilst closing channel");
            }
        }
    }

    public void tick() {
        synchronized (this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();

            while (iterator.hasNext()) {
                final Connection connection = iterator.next();
                if (!connection.isConnecting()) {
                    if (connection.isConnected()) {
                        try {
                            connection.tick();
                        } catch (Exception exception) {
                            if (connection.isLocal()) {
                                CrashReport crashReport = CrashReport.of(exception, "Ticking memory connection");
                                CrashReportCategory crashReportCategory = crashReport.addCategory("Ticking connection");
                                crashReportCategory.add("Connection", new CrashReportDetail<String>() {
                                    public String call() throws Exception {
                                        return connection.toString();
                                    }
                                });
                                throw new CrashException(crashReport);
                            }

                            LOGGER.warn("Failed to handle packet for {}", connection.getAddress(), exception);
                            final LiteralText literalText = new LiteralText("Internal server error");
                            connection.send(new DisconnectS2CPacket(literalText), new GenericFutureListener<Future<? super Void>>() {
                                @Override
                                public void operationComplete(Future<? super Void> future) throws Exception {
                                    connection.disconnect(literalText);
                                }
                            });
                            connection.disableAutoRead();
                        }
                    } else {
                        iterator.remove();
                        connection.handleDisconnection();
                    }
                }
            }
        }
    }

    public MinecraftServer getServer() {
        return this.server;
    }
}

