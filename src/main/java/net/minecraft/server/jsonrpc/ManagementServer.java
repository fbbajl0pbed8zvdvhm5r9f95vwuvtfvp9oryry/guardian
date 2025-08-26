package net.minecraft.server.jsonrpc;

import com.google.common.collect.Sets;
import com.google.common.net.HostAndPort;
import com.google.common.util.concurrent.ThreadFactoryBuilder;
import com.mojang.logging.LogUtils;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelException;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.ChannelOption;
import io.netty.channel.nio.NioEventLoopGroup;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.websocketx.WebSocketServerProtocolHandler;
import io.netty.handler.logging.LogLevel;
import io.netty.handler.logging.LoggingHandler;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.internalapi.MinecraftAllowListService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftApi;
import net.minecraft.server.jsonrpc.internalapi.MinecraftBanListService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftGameRuleService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftOperatorListService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftPlayerListService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftServerSettingsService;
import net.minecraft.server.jsonrpc.internalapi.MinecraftServerStateService;
import net.minecraft.server.jsonrpc.websocket.JsonToWebSocketEncoder;
import net.minecraft.server.jsonrpc.websocket.WebSocketToJsonCodec;
import org.slf4j.Logger;

public class ManagementServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final HostAndPort hostAndPort;
    private final Set<Connection> connections = Sets.newIdentityHashSet();

    public ManagementServer(HostAndPort hostAndPort) {
        this.hostAndPort = hostAndPort;
    }

    public void onConnected(Connection connection) {
        synchronized (this.connections) {
            this.connections.add(connection);
        }
    }

    public void onDisconnected(Connection connection) {
        synchronized (this.connections) {
            this.connections.remove(connection);
        }
    }

    public void start(DedicatedServer dedicatedServer) {
        final JsonRpcLogger jsonRpcLogger = new JsonRpcLogger();
        final MinecraftApi minecraftApi = getApiService(dedicatedServer, jsonRpcLogger);
        dedicatedServer.notificationManager().registerService(new JsonRpcNotificationService(minecraftApi, this));
        LOGGER.info("Json-RPC Management connection listening on " + this.hostAndPort);
        new ServerBootstrap()
            .handler(new LoggingHandler(LogLevel.DEBUG))
            .channel(NioServerSocketChannel.class)
            .childHandler(
                new ChannelInitializer<Channel>() {
                    @Override
                    protected void initChannel(Channel channel) {
                        try {
                            channel.config().setOption(ChannelOption.TCP_NODELAY, true);
                        } catch (ChannelException var3) {
                        }

                        channel.pipeline()
                            .addLast(new HttpServerCodec())
                            .addLast(new HttpObjectAggregator(65536))
                            .addLast(new WebSocketServerProtocolHandler("/"))
                            .addLast(new WebSocketToJsonCodec())
                            .addLast(new JsonToWebSocketEncoder())
                            .addLast(new Connection(channel, ManagementServer.this, minecraftApi, jsonRpcLogger));
                    }
                }
            )
            .group(new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Management server IO #%d").setDaemon(true).build()))
            .localAddress(this.hostAndPort.getHost(), this.hostAndPort.getPort())
            .bind()
            .syncUninterruptibly();
    }

    private static MinecraftApi getApiService(DedicatedServer dedicatedServer, JsonRpcLogger jsonRpcLogger) {
        MinecraftAllowListService minecraftAllowListService = new MinecraftAllowListService(dedicatedServer, jsonRpcLogger);
        MinecraftBanListService minecraftBanListService = new MinecraftBanListService(dedicatedServer, jsonRpcLogger);
        MinecraftPlayerListService minecraftPlayerListService = new MinecraftPlayerListService(dedicatedServer, jsonRpcLogger);
        MinecraftGameRuleService minecraftGameRuleService = new MinecraftGameRuleService(dedicatedServer, jsonRpcLogger);
        MinecraftOperatorListService minecraftOperatorListService = new MinecraftOperatorListService(dedicatedServer, jsonRpcLogger);
        MinecraftServerSettingsService minecraftServerSettingsService = new MinecraftServerSettingsService(dedicatedServer, jsonRpcLogger);
        MinecraftServerStateService minecraftServerStateService = new MinecraftServerStateService(dedicatedServer, jsonRpcLogger);
        return new MinecraftApi(
            minecraftAllowListService,
            minecraftBanListService,
            minecraftPlayerListService,
            minecraftGameRuleService,
            minecraftOperatorListService,
            minecraftServerSettingsService,
            minecraftServerStateService,
            dedicatedServer
        );
    }

    public void tick() {
        this.forEachConnection(Connection::tick);
    }

    void forEachConnection(Consumer<Connection> consumer) {
        synchronized (this.connections) {
            this.connections.forEach(consumer);
        }
    }
}

