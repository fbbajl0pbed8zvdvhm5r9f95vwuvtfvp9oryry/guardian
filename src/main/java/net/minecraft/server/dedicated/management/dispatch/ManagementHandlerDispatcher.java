package net.minecraft.server.dedicated.management.dispatch;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.DedicatedServerSubmitter;
import net.minecraft.server.dedicated.management.ManagementLogger;
import net.minecraft.server.dedicated.management.Submitter;
import net.minecraft.server.dedicated.management.handler.AllowlistManagementHandler;
import net.minecraft.server.dedicated.management.handler.AllowlistManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.BanManagementHandler;
import net.minecraft.server.dedicated.management.handler.BanManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.GameRuleManagementHandler;
import net.minecraft.server.dedicated.management.handler.GameRuleManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.OperatorManagementHandler;
import net.minecraft.server.dedicated.management.handler.OperatorManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.PlayerListManagementHandler;
import net.minecraft.server.dedicated.management.handler.PlayerListManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.PropertiesManagementHandler;
import net.minecraft.server.dedicated.management.handler.PropertiesManagementHandlerImpl;
import net.minecraft.server.dedicated.management.handler.ServerManagementHandler;
import net.minecraft.server.dedicated.management.handler.ServerManagementHandlerImpl;
import net.minecraft.server.dedicated.management.listener.CompositeManagementListener;

public class ManagementHandlerDispatcher {
    private final CompositeManagementListener listener;
    private final AllowlistManagementHandler allowlistHandler;
    private final BanManagementHandler banHandler;
    private final PlayerListManagementHandler playerListHandler;
    private final GameRuleManagementHandler gameRuleHandler;
    private final OperatorManagementHandler operatorHandler;
    private final PropertiesManagementHandler propertiesHandler;
    private final ServerManagementHandler serverHandler;
    private final Submitter submitter;

    public ManagementHandlerDispatcher(
        CompositeManagementListener listener,
        AllowlistManagementHandler allowlistHandler,
        BanManagementHandler banHandler,
        PlayerListManagementHandler playerListHandler,
        GameRuleManagementHandler gameRuleHandler,
        OperatorManagementHandler operatorHandler,
        PropertiesManagementHandler propertiesHandler,
        ServerManagementHandler serverHandler,
        Submitter submitter
    ) {
        this.listener = listener;
        this.allowlistHandler = allowlistHandler;
        this.banHandler = banHandler;
        this.playerListHandler = playerListHandler;
        this.gameRuleHandler = gameRuleHandler;
        this.operatorHandler = operatorHandler;
        this.propertiesHandler = propertiesHandler;
        this.serverHandler = serverHandler;
        this.submitter = submitter;
    }

    public <V> CompletableFuture<V> submit(Supplier<V> task) {
        return this.submitter.submit(task);
    }

    public CompletableFuture<Void> submit(Runnable task) {
        return this.submitter.submit(task);
    }

    public AllowlistManagementHandler getAllowlistHandler() {
        return this.allowlistHandler;
    }

    public BanManagementHandler getBanHandler() {
        return this.banHandler;
    }

    public PlayerListManagementHandler getPlayerListHandler() {
        return this.playerListHandler;
    }

    public GameRuleManagementHandler getGameRuleHandler() {
        return this.gameRuleHandler;
    }

    public OperatorManagementHandler getOperatorHandler() {
        return this.operatorHandler;
    }

    public PropertiesManagementHandler getPropertiesHandler() {
        return this.propertiesHandler;
    }

    public ServerManagementHandler getServerHandler() {
        return this.serverHandler;
    }

    public CompositeManagementListener getListener() {
        return this.listener;
    }

    public static ManagementHandlerDispatcher create(MinecraftDedicatedServer server) {
        ManagementLogger managementLogger = new ManagementLogger();
        AllowlistManagementHandlerImpl allowlistManagementHandlerImpl = new AllowlistManagementHandlerImpl(server, managementLogger);
        BanManagementHandlerImpl banManagementHandlerImpl = new BanManagementHandlerImpl(server, managementLogger);
        PlayerListManagementHandlerImpl playerListManagementHandlerImpl = new PlayerListManagementHandlerImpl(server, managementLogger);
        GameRuleManagementHandlerImpl gameRuleManagementHandlerImpl = new GameRuleManagementHandlerImpl(server, managementLogger);
        OperatorManagementHandlerImpl operatorManagementHandlerImpl = new OperatorManagementHandlerImpl(server, managementLogger);
        PropertiesManagementHandlerImpl propertiesManagementHandlerImpl = new PropertiesManagementHandlerImpl(server, managementLogger);
        ServerManagementHandlerImpl serverManagementHandlerImpl = new ServerManagementHandlerImpl(server, managementLogger);
        Submitter submitter = new DedicatedServerSubmitter(server);
        return new ManagementHandlerDispatcher(
            server.getManagementListener(),
            allowlistManagementHandlerImpl,
            banManagementHandlerImpl,
            playerListManagementHandlerImpl,
            gameRuleManagementHandlerImpl,
            operatorManagementHandlerImpl,
            propertiesManagementHandlerImpl,
            serverManagementHandlerImpl,
            submitter
        );
    }

    public static ManagementHandlerDispatcher.Builder builder() {
        return new ManagementHandlerDispatcher.Builder();
    }

    public static class Builder {
        private CompositeManagementListener managementListener;
        private AllowlistManagementHandler allowlistHandler;
        private BanManagementHandler banHandler;
        private PlayerListManagementHandler playerListHandler;
        private GameRuleManagementHandler gameRuleHanler;
        private OperatorManagementHandler operatorHandler;
        private PropertiesManagementHandler propertiesHandler;
        private ServerManagementHandler serverHandler;
        private Submitter submitter;

        Builder() {
        }

        public ManagementHandlerDispatcher.Builder submitter(Submitter submitter) {
            this.submitter = submitter;
            return this;
        }

        public ManagementHandlerDispatcher.Builder managementListener(CompositeManagementListener managementListener) {
            this.managementListener = managementListener;
            return this;
        }

        public ManagementHandlerDispatcher.Builder allowlistHandler(AllowlistManagementHandler allowlistHandler) {
            this.allowlistHandler = allowlistHandler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder banHandler(BanManagementHandler banHandler) {
            this.banHandler = banHandler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder playerListHandler(PlayerListManagementHandler playerListHandler) {
            this.playerListHandler = playerListHandler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder gameRuleHanler(GameRuleManagementHandler gameRuleHanler) {
            this.gameRuleHanler = gameRuleHanler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder operatorHandler(OperatorManagementHandler operatorHandler) {
            this.operatorHandler = operatorHandler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder propertiesHandler(PropertiesManagementHandler propertiesHandler) {
            this.propertiesHandler = propertiesHandler;
            return this;
        }

        public ManagementHandlerDispatcher.Builder serverHandler(ServerManagementHandler serverHandler) {
            this.serverHandler = serverHandler;
            return this;
        }

        public ManagementHandlerDispatcher build() {
            return new ManagementHandlerDispatcher(
                this.managementListener,
                this.allowlistHandler,
                this.banHandler,
                this.playerListHandler,
                this.gameRuleHanler,
                this.operatorHandler,
                this.propertiesHandler,
                this.serverHandler,
                this.submitter
            );
        }
    }
}

