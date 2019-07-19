package net.minecraft.server.network;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelFuture;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.epoll.Epoll;
import io.netty.channel.epoll.EpollEventLoopGroup;
import io.netty.channel.epoll.EpollServerSocketChannel;
import io.netty.channel.local.LocalAddress;
import io.netty.channel.local.LocalServerChannel;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketDecoder;
import net.minecraft.network.PacketEncoder;
import net.minecraft.network.Varint21FrameDecoder;
import net.minecraft.network.Varint21LengthFieldPrepender;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundDisconnectPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.LazyLoadedValue;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerConnectionListener {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final LazyLoadedValue<NioEventLoopGroup> SERVER_EVENT_GROUP = new LazyLoadedValue(() -> {
        return new NioEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Server IO #%d").setDaemon(true).build());
    });
    public static final LazyLoadedValue<EpollEventLoopGroup> SERVER_EPOLL_EVENT_GROUP = new LazyLoadedValue(() -> {
        return new EpollEventLoopGroup(0, (new ThreadFactoryBuilder()).setNameFormat("Netty Epoll Server IO #%d").setDaemon(true).build());
    });
    private final MinecraftServer server;
    public volatile boolean running;
    private final List<ChannelFuture> channels = Collections.synchronizedList(Lists.newArrayList());
    private final List<Connection> connections = Collections.synchronizedList(Lists.newArrayList());

    public ServerConnectionListener(MinecraftServer minecraftServer) {
        this.server = minecraftServer;
        this.running = true;
    }

    public void startTcpServerListener(@Nullable InetAddress inetAddress, int i) throws IOException {
        synchronized(this.channels) {
            Class class_2;
            LazyLoadedValue lazyLoadedValue2;
            if (Epoll.isAvailable() && this.server.isEpollEnabled()) {
                class_2 = EpollServerSocketChannel.class;
                lazyLoadedValue2 = SERVER_EPOLL_EVENT_GROUP;
                LOGGER.info("Using epoll channel type");
            } else {
                class_2 = NioServerSocketChannel.class;
                lazyLoadedValue2 = SERVER_EVENT_GROUP;
                LOGGER.info("Using default channel type");
            }

            this.channels.add(((ServerBootstrap)((ServerBootstrap)(new ServerBootstrap()).channel(class_2)).childHandler(new ChannelInitializer<Channel>() {
                protected void initChannel(Channel channel) throws Exception {
                    try {
                        channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                    } catch (ChannelException var3) {
                    }

                    channel.pipeline().addLast((String)"timeout", (ChannelHandler)(new ReadTimeoutHandler(30))).addLast((String)"legacy_query", (ChannelHandler)(new LegacyQueryHandler(ServerConnectionListener.this))).addLast((String)"splitter", (ChannelHandler)(new Varint21FrameDecoder())).addLast((String)"decoder", (ChannelHandler)(new PacketDecoder(PacketFlow.SERVERBOUND))).addLast((String)"prepender", (ChannelHandler)(new Varint21LengthFieldPrepender())).addLast((String)"encoder", (ChannelHandler)(new PacketEncoder(PacketFlow.CLIENTBOUND)));
                    Connection connection = new Connection(PacketFlow.SERVERBOUND);
                    ServerConnectionListener.this.connections.add(connection);
                    channel.pipeline().addLast((String)"packet_handler", (ChannelHandler)connection);
                    connection.setListener(new ServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, connection));
                }
            }).group((EventLoopGroup)lazyLoadedValue2.get()).localAddress(inetAddress, i)).bind().syncUninterruptibly());
        }
    }

    @Environment(EnvType.CLIENT)
    public SocketAddress startMemoryChannel() {
        ChannelFuture channelFuture2;
        synchronized(this.channels) {
            channelFuture2 = ((ServerBootstrap)((ServerBootstrap)(new ServerBootstrap()).channel(LocalServerChannel.class)).childHandler(new ChannelInitializer<Channel>() {
                protected void initChannel(Channel channel) throws Exception {
                    Connection connection = new Connection(PacketFlow.SERVERBOUND);
                    connection.setListener(new MemoryServerHandshakePacketListenerImpl(ServerConnectionListener.this.server, connection));
                    ServerConnectionListener.this.connections.add(connection);
                    channel.pipeline().addLast((String)"packet_handler", (ChannelHandler)connection);
                }
            }).group((EventLoopGroup)SERVER_EVENT_GROUP.get()).localAddress(LocalAddress.ANY)).bind().syncUninterruptibly();
            this.channels.add(channelFuture2);
        }

        return channelFuture2.channel().localAddress();
    }

    public void stop() {
        this.running = false;
        Iterator var1 = this.channels.iterator();

        while(var1.hasNext()) {
            ChannelFuture channelFuture = (ChannelFuture)var1.next();

            try {
                channelFuture.channel().close().sync();
            } catch (InterruptedException var4) {
                LOGGER.error("Interrupted whilst closing channel");
            }
        }

    }

    public void tick() {
        synchronized(this.connections) {
            Iterator<Connection> iterator = this.connections.iterator();

            while(true) {
                while(true) {
                    Connection connection;
                    do {
                        if (!iterator.hasNext()) {
                            return;
                        }

                        connection = (Connection)iterator.next();
                    } while(connection.isConnecting());

                    if (connection.isConnected()) {
                        try {
                            connection.tick();
                        } catch (Exception var8) {
                            if (connection.isMemoryConnection()) {
                                CrashReport crashReport = CrashReport.forThrowable(var8, "Ticking memory connection");
                                CrashReportCategory crashReportCategory = crashReport.addCategory("Ticking connection");
                                crashReportCategory.setDetail("Connection", connection::toString);
                                throw new ReportedException(crashReport);
                            }

                            LOGGER.warn((String)"Failed to handle packet for {}", (Object)connection.getRemoteAddress(), (Object)var8);
                            Component component = new TextComponent("Internal server error");
                            connection.send(new ClientboundDisconnectPacket(component), (future) -> {
                                connection.disconnect(component);
                            });
                            connection.setReadOnly();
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

