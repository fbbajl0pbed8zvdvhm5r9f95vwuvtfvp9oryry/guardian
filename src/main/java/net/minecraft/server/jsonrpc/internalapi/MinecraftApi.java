package net.minecraft.server.jsonrpc.internalapi;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.server.dedicated.DedicatedServer;

public class MinecraftApi {
    private final MinecraftAllowListService allowListService;
    private final MinecraftBanListService banListService;
    private final MinecraftPlayerListService playerListService;
    private final MinecraftGameRuleService gameRuleService;
    private final MinecraftOperatorListService operatorListService;
    private final MinecraftServerSettingsService serverSettingsService;
    private final MinecraftServerStateService serverStateService;
    private final DedicatedServer server;

    public MinecraftApi(
        MinecraftAllowListService minecraftAllowListService,
        MinecraftBanListService minecraftBanListService,
        MinecraftPlayerListService minecraftPlayerListService,
        MinecraftGameRuleService minecraftGameRuleService,
        MinecraftOperatorListService minecraftOperatorListService,
        MinecraftServerSettingsService minecraftServerSettingsService,
        MinecraftServerStateService minecraftServerStateService,
        DedicatedServer dedicatedServer
    ) {
        this.allowListService = minecraftAllowListService;
        this.banListService = minecraftBanListService;
        this.playerListService = minecraftPlayerListService;
        this.gameRuleService = minecraftGameRuleService;
        this.operatorListService = minecraftOperatorListService;
        this.serverSettingsService = minecraftServerSettingsService;
        this.serverStateService = minecraftServerStateService;
        this.server = dedicatedServer;
    }

    public <V> CompletableFuture<V> submit(Supplier<V> supplier) {
        return this.server.submit(supplier);
    }

    public CompletableFuture<Void> submit(Runnable runnable) {
        return this.server.submit(runnable);
    }

    public MinecraftAllowListService allowListService() {
        return this.allowListService;
    }

    public MinecraftBanListService banListService() {
        return this.banListService;
    }

    public MinecraftPlayerListService playerListService() {
        return this.playerListService;
    }

    public MinecraftGameRuleService gameRuleService() {
        return this.gameRuleService;
    }

    public MinecraftOperatorListService operatorListService() {
        return this.operatorListService;
    }

    public MinecraftServerSettingsService serverSettingsService() {
        return this.serverSettingsService;
    }

    public MinecraftServerStateService serverStateService() {
        return this.serverStateService;
    }
}

