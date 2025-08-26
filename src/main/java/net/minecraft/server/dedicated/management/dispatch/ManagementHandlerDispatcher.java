package net.minecraft.server.dedicated.management.dispatch;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.handler.AllowlistManagementHandler;
import net.minecraft.server.dedicated.management.handler.BanManagementHandler;
import net.minecraft.server.dedicated.management.handler.GameRuleManagementHandler;
import net.minecraft.server.dedicated.management.handler.OperatorManagementHandler;
import net.minecraft.server.dedicated.management.handler.PlayerListManagementHandler;
import net.minecraft.server.dedicated.management.handler.PropertiesManagementHandler;
import net.minecraft.server.dedicated.management.handler.ServerManagementHandler;

public class ManagementHandlerDispatcher {
    private final AllowlistManagementHandler allowlistHandler;
    private final BanManagementHandler banHandler;
    private final PlayerListManagementHandler playerListHandler;
    private final GameRuleManagementHandler gameRuleHandler;
    private final OperatorManagementHandler operatorHandler;
    private final PropertiesManagementHandler propertiesHandler;
    private final ServerManagementHandler serverHandler;
    private final MinecraftDedicatedServer server;

    public ManagementHandlerDispatcher(
        AllowlistManagementHandler allowlistHandler,
        BanManagementHandler banHandler,
        PlayerListManagementHandler playerListHandler,
        GameRuleManagementHandler gameRuleHandler,
        OperatorManagementHandler operatorHandler,
        PropertiesManagementHandler propertiesHandler,
        ServerManagementHandler serverHandler,
        MinecraftDedicatedServer server
    ) {
        this.allowlistHandler = allowlistHandler;
        this.banHandler = banHandler;
        this.playerListHandler = playerListHandler;
        this.gameRuleHandler = gameRuleHandler;
        this.operatorHandler = operatorHandler;
        this.propertiesHandler = propertiesHandler;
        this.serverHandler = serverHandler;
        this.server = server;
    }

    public <V> CompletableFuture<V> submit(Supplier<V> task) {
        return this.server.submit(task);
    }

    public CompletableFuture<Void> submit(Runnable task) {
        return this.server.submit(task);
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
}

