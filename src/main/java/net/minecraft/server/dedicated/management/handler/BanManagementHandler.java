package net.minecraft.server.dedicated.management.handler;

import java.util.Collection;
import net.minecraft.server.BannedIpEntry;
import net.minecraft.server.BannedPlayerEntry;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;

public class BanManagementHandler {
    private final MinecraftServer server;
    private final ManagementLogger logger;

    public BanManagementHandler(MinecraftServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    public void addPlayer(BannedPlayerEntry entry, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Add player '{}' to banlist. Reason: '{}'", entry.toText(), entry.getReason());
        this.server.getPlayerManager().getUserBanList().add(entry);
    }

    public void removePlayer(PlayerConfigEntry entry, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Remove player '{}' from banlist", entry);
        this.server.getPlayerManager().getUserBanList().remove(entry);
    }

    public Collection<BannedPlayerEntry> getUserBanList() {
        return this.server.getPlayerManager().getUserBanList().values();
    }

    public Collection<BannedIpEntry> getIpBanList() {
        return this.server.getPlayerManager().getIpBanList().values();
    }

    public void addIpAddress(BannedIpEntry entry, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Add ip '{}' to ban list", entry.getKey());
        this.server.getPlayerManager().getIpBanList().add(entry);
    }

    public void clearIpBanList(ManagementConnectionId remote) {
        this.logger.logAction(remote, "Clear ip ban list");
        this.server.getPlayerManager().getIpBanList().clear();
    }

    public void removeIpAddress(String ipAddress, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Remove ip '{}' from ban list", ipAddress);
        this.server.getPlayerManager().getIpBanList().remove(ipAddress);
    }
}

