package net.minecraft.server.dedicated.management;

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
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.dispatch.ManagementHandlerDispatcher;
import net.minecraft.server.dedicated.management.handler.AllowlistManagementHandler;
import net.minecraft.server.dedicated.management.handler.BanManagementHandler;
import net.minecraft.server.dedicated.management.handler.GameRuleManagementHandler;
import net.minecraft.server.dedicated.management.handler.OperatorManagementHandler;
import net.minecraft.server.dedicated.management.handler.PlayerListManagementHandler;
import net.minecraft.server.dedicated.management.handler.PropertiesManagementHandler;
import net.minecraft.server.dedicated.management.handler.ServerManagementHandler;
import net.minecraft.server.dedicated.management.listener.NotificationManagementListener;
import org.slf4j.Logger;

public class ManagementServer {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final HostAndPort address;
    private final Set<ManagementConnectionHandler> connectionHandlers = Sets.newIdentityHashSet();

    public ManagementServer(HostAndPort address) {
        this.address = address;
    }

    public void onConnectionOpen(ManagementConnectionHandler handler) {
        synchronized (this.connectionHandlers) {
            this.connectionHandlers.add(handler);
        }
    }

    public void onConnectionClose(ManagementConnectionHandler handler) {
        synchronized (this.connectionHandlers) {
            this.connectionHandlers.remove(handler);
        }
    }

    public void listen(MinecraftDedicatedServer server) {
        final ManagementLogger managementLogger = new ManagementLogger();
        final ManagementHandlerDispatcher managementHandlerDispatcher = createDispatcher(server, managementLogger);
        server.getManagementListener().addListener(new NotificationManagementListener(managementHandlerDispatcher, this));
        LOGGER.info("Json-RPC Management connection listening on " + this.address);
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
                            .addLast(new WebSocketFrameToJsonElementDecoder())
                            .addLast(new JsonElementToWebSocketFrameEncoder())
                            .addLast(new ManagementConnectionHandler(channel, ManagementServer.this, managementHandlerDispatcher, managementLogger));
                    }
                }
            )
            .group(new NioEventLoopGroup(0, new ThreadFactoryBuilder().setNameFormat("Management server IO #%d").setDaemon(true).build()))
            .localAddress(this.address.getHost(), this.address.getPort())
            .bind()
            .syncUninterruptibly();
    }

    private static ManagementHandlerDispatcher createDispatcher(MinecraftDedicatedServer server, ManagementLogger logger) {
        AllowlistManagementHandler allowlistManagementHandler = new AllowlistManagementHandler(server, logger);
        BanManagementHandler banManagementHandler = new BanManagementHandler(server, logger);
        PlayerListManagementHandler playerListManagementHandler = new PlayerListManagementHandler(server, logger);
        GameRuleManagementHandler gameRuleManagementHandler = new GameRuleManagementHandler(server, logger);
        OperatorManagementHandler operatorManagementHandler = new OperatorManagementHandler(server, logger);
        PropertiesManagementHandler propertiesManagementHandler = new PropertiesManagementHandler(server, logger);
        ServerManagementHandler serverManagementHandler = new ServerManagementHandler(server, logger);
        return new ManagementHandlerDispatcher(
            allowlistManagementHandler,
            banManagementHandler,
            playerListManagementHandler,
            gameRuleManagementHandler,
            operatorManagementHandler,
            propertiesManagementHandler,
            serverManagementHandler,
            server
        );
    }

    public void processTimeouts() {
        this.forEachConnection(ManagementConnectionHandler::processTimeouts);
    }

    void forEachConnection(Consumer<ManagementConnectionHandler> task) {
        synchronized (this.connectionHandlers) {
            this.connectionHandlers.forEach(task);
        }
    }
}

