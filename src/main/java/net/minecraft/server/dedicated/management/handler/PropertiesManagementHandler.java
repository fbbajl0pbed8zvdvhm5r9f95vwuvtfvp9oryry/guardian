package net.minecraft.server.dedicated.management.handler;

import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;

public class PropertiesManagementHandler {
    private final MinecraftDedicatedServer server;
    private final ManagementLogger logger;

    public PropertiesManagementHandler(MinecraftDedicatedServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    public boolean getAutosave() {
        return this.server.getAutosave();
    }

    public boolean setAutosave(boolean autosaveEnabled, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update autosave from {} to {}", this.getAutosave(), autosaveEnabled);
        this.server.setAutosave(autosaveEnabled);
        return this.getAutosave();
    }

    public Difficulty getDifficulty() {
        return this.server.getSaveProperties().getDifficulty();
    }

    public Difficulty setDifficulty(Difficulty difficulty, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update difficulty from '{}' to '{}'", this.getDifficulty(), difficulty);
        this.server.setDifficulty(difficulty);
        return this.getDifficulty();
    }

    public boolean getEnforceAllowlist() {
        return this.server.isEnforceWhitelist();
    }

    public boolean setEnforceAllowlist(boolean enforceAllowlist, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update enforce allowlist from {} to {}", this.getEnforceAllowlist(), enforceAllowlist);
        this.server.setEnforceWhitelist(enforceAllowlist);
        this.server.kickNonWhitelistedPlayers();
        return this.getEnforceAllowlist();
    }

    public boolean getUseAllowlist() {
        return this.server.getUseAllowlist();
    }

    public boolean setUseAllowlist(boolean useAllowlist, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update using allowlist from {} to {}", this.getUseAllowlist(), useAllowlist);
        this.server.setUseAllowlist(useAllowlist);
        this.server.kickNonWhitelistedPlayers();
        return this.getUseAllowlist();
    }

    public int getMaxPlayers() {
        return this.server.getMaxPlayerCount();
    }

    public int setMaxPlayers(int maxPlayers, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update max players from {} to {}", this.getMaxPlayers(), maxPlayers);
        this.server.setMaxPlayers(maxPlayers);
        return this.getMaxPlayers();
    }

    public int getPauseWhenEmptySeconds() {
        return this.server.getPauseWhenEmptySeconds();
    }

    public int setPauseWhenEmptySeconds(int pauseWhenEmptySeconds, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update pause when empty from {} seconds to {} seconds", this.getPauseWhenEmptySeconds(), pauseWhenEmptySeconds);
        this.server.setPauseWhenEmptySeconds(pauseWhenEmptySeconds);
        return this.getPauseWhenEmptySeconds();
    }

    public int getPlayerIdleTimeout() {
        return this.server.getPlayerIdleTimeout();
    }

    public int setPlayerIdleTimeout(int playerIdleTimeout, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update player idle timeout from {} minutes to {} minutes", this.getPlayerIdleTimeout(), playerIdleTimeout);
        this.server.setPlayerIdleTimeout(playerIdleTimeout);
        return this.getPlayerIdleTimeout();
    }

    public boolean getAllowFlight() {
        return this.server.isFlightEnabled();
    }

    public boolean setAllowFlight(boolean allowFlight, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update allow flight from {} to {}", this.getAllowFlight(), allowFlight);
        this.server.setAllowFlight(allowFlight);
        return this.getAllowFlight();
    }

    public int getSpawnProtectionRadius() {
        return this.server.getSpawnProtectionRadius();
    }

    public int setSpawnProtectionRadius(int spawnProtectionRadius, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update spawn protection radius from {} to {}", this.getSpawnProtectionRadius(), spawnProtectionRadius);
        this.server.setSpawnProtectionRadius(spawnProtectionRadius);
        return this.getSpawnProtectionRadius();
    }

    public String getMotd() {
        return this.server.getServerMotd();
    }

    public String setMotd(String motd, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update MOTD from '{}' to '{}'", this.getMotd(), motd);
        this.server.setMotd(motd);
        return this.getMotd();
    }

    public boolean getForceGameMode() {
        return this.server.getForceGameMode();
    }

    public boolean setForceGameMode(boolean forceGameMode, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update force game mode from {} to {}", this.getForceGameMode(), forceGameMode);
        this.server.setForceGameMode(forceGameMode);
        return this.getForceGameMode();
    }

    public GameMode getGameMode() {
        return this.server.getGameMode();
    }

    public GameMode setGameMode(GameMode gameMode, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update game mode from '{}' to '{}'", this.getGameMode(), gameMode);
        this.server.setGameMode(gameMode);
        return this.getGameMode();
    }

    public int getViewDistance() {
        return this.server.getViewDistance();
    }

    public int setViewDistance(int viewDistance, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update view distance from {} to {}", this.getViewDistance(), viewDistance);
        this.server.setViewDistance(viewDistance);
        return this.getViewDistance();
    }

    public int getSimulationDistance() {
        return this.server.getSimulationDistance();
    }

    public int setSimulationDistance(int simulationDistance, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update simulation distance from {} to {}", this.getSimulationDistance(), simulationDistance);
        this.server.setSimulationDistance(simulationDistance);
        return this.getSimulationDistance();
    }

    public boolean getAcceptTransfers() {
        return this.server.acceptsTransfers();
    }

    public boolean setAcceptTransfers(boolean acceptTransfers, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update accepts transfers from {} to {}", this.getAcceptTransfers(), acceptTransfers);
        this.server.setAcceptTransfers(acceptTransfers);
        return this.getAcceptTransfers();
    }

    public int getStatusHeartbeatInterval() {
        return this.server.getStatusHeartbeatInterval();
    }

    public int setStatusHeartbeatInterval(int statusHeartbeatInterval, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update status heartbeat interval from {} to {}", this.getStatusHeartbeatInterval(), statusHeartbeatInterval);
        this.server.setStatusHeartbeatInterval(statusHeartbeatInterval);
        return this.getStatusHeartbeatInterval();
    }

    public int getOperatorUserPermissionLevel() {
        return this.server.getOpPermissionLevel();
    }

    public int setOperatorUserPermissionLevel(int operatorUserPermissionLevel, ManagementConnectionId remote) {
        this.logger
            .logAction(remote, "Update operator user permission level from {} to {}", this.getOperatorUserPermissionLevel(), operatorUserPermissionLevel);
        this.server.setOperatorUserPermissionLevel(operatorUserPermissionLevel);
        return this.getOperatorUserPermissionLevel();
    }

    public boolean getHideOnlinePlayers() {
        return this.server.hideOnlinePlayers();
    }

    public boolean setHideOnlinePlayers(boolean hideOnlinePlayers, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update hides online players from {} to {}", this.getHideOnlinePlayers(), hideOnlinePlayers);
        this.server.setHideOnlinePlayers(hideOnlinePlayers);
        return this.getHideOnlinePlayers();
    }

    public boolean getStatusReplies() {
        return this.server.acceptsStatusQuery();
    }

    public boolean setStatusReplies(boolean repliesToStatus, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update replies to status from {} to {}", this.getStatusReplies(), repliesToStatus);
        this.server.setStatusReplies(repliesToStatus);
        return this.getStatusReplies();
    }

    public int getEntityBroadcastRange() {
        return this.server.getEntityBroadcastRange();
    }

    public int setEntityBroadcastRange(int entityBroadcastRange, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Update entity broadcast range percentage from {}% to {}%", this.getEntityBroadcastRange(), entityBroadcastRange);
        this.server.setEntityBroadcastRange(entityBroadcastRange);
        return this.getEntityBroadcastRange();
    }
}

