package net.minecraft.server.dedicated.management.handler;

import java.util.Collection;
import java.util.Optional;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OperatorEntry;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;

public class OperatorManagementHandler {
    private final MinecraftServer server;
    private final ManagementLogger logger;

    public OperatorManagementHandler(MinecraftServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    public Collection<OperatorEntry> getOperators() {
        return this.server.getPlayerManager().getOpList().values();
    }

    public void addToOperators(
        PlayerConfigEntry player, Optional<Integer> permissionLevel, Optional<Boolean> canBypassPlayerLimit, ManagementConnectionId remote
    ) {
        this.logger.logAction(remote, "Op '{}'", player);
        this.server.getPlayerManager().addToOperators(player, permissionLevel, canBypassPlayerLimit);
    }

    public void addToOperators(PlayerConfigEntry player, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Op '{}'", player);
        this.server.getPlayerManager().addToOperators(player);
    }

    public void removeFromOperators(PlayerConfigEntry player, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Deop '{}'", player);
        this.server.getPlayerManager().removeFromOperators(player);
    }

    public void clearOperators(ManagementConnectionId remote) {
        this.logger.logAction(remote, "Clear operator list");
        this.server.getPlayerManager().getOpList().clear();
    }
}

