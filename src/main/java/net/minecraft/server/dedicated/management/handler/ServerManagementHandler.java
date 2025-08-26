package net.minecraft.server.dedicated.management.handler;

import java.util.Collection;
import java.util.List;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public class ServerManagementHandler {
    private final MinecraftDedicatedServer server;
    private final ManagementLogger logger;

    public ServerManagementHandler(MinecraftDedicatedServer server, ManagementLogger logger) {
        this.server = server;
        this.logger = logger;
    }

    public boolean isLoading() {
        return this.server.isLoading();
    }

    public boolean save(boolean suppressLogs, boolean flush, boolean force, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Save everything. SuppressLogs: {}, flush: {}, force: {}", suppressLogs, flush, force);
        return this.server.saveAll(suppressLogs, flush, force);
    }

    public void stop(boolean waitForShutdown, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Halt server. WaitForShutdown: {}", waitForShutdown);
        this.server.stop(waitForShutdown);
    }

    public void broadcastMessage(Text message, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Send system message: '{}'", message.getString());
        this.server.sendMessage(message);
    }

    public void sendMessageTo(Text message, boolean overlay, Collection<ServerPlayerEntity> players, ManagementConnectionId remote) {
        List<String> list = players.stream().map(player -> player.getName().getString()).toList();
        this.logger.logAction(remote, "Send system message to '{}' players (overlay: {}): '{}'", list.size(), overlay, message.getString());

        for (ServerPlayerEntity serverPlayerEntity : players) {
            if (overlay) {
                serverPlayerEntity.sendMessageToClient(message, true);
            } else {
                serverPlayerEntity.sendMessage(message);
            }
        }
    }

    public void broadcastMessage(Text message, boolean overlay, ManagementConnectionId remote) {
        this.logger.logAction(remote, "Broadcast system message (overlay: {}): '{}'", overlay, message.getString());

        for (ServerPlayerEntity serverPlayerEntity : this.server.getPlayerManager().getPlayerList()) {
            if (overlay) {
                serverPlayerEntity.sendMessageToClient(message, true);
            } else {
                serverPlayerEntity.sendMessage(message);
            }
        }
    }
}

