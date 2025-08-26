package net.minecraft.server.dedicated.management.handler;

import java.util.Collection;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.WhitelistEntry;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;

public class AllowlistManagementHandler {
    private final MinecraftDedicatedServer server;
    private final ManagementLogger logger;

    public AllowlistManagementHandler(MinecraftDedicatedServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    public Collection<WhitelistEntry> getAllowlist() {
        return this.server.getPlayerManager().getWhitelist().values();
    }

    public boolean add(WhitelistEntry player, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Add player '{}' to allowlist", player.getKey());
        return this.server.getPlayerManager().getWhitelist().add(player);
    }

    public void clear(ManagementConnectionId remote) {
        this.logger.logAction(remote, "Clear allowlist");
        this.server.getPlayerManager().getWhitelist().clear();
    }

    public void remove(PlayerConfigEntry player, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Remove player '{}' from allowlist", player);
        this.server.getPlayerManager().getWhitelist().remove(player);
    }

    public void kickUnlisted(ManagementConnectionId remote) {
        this.logger.logAction(remote, "Kick unlisted players");
        this.server.kickNonWhitelistedPlayers();
    }
}

