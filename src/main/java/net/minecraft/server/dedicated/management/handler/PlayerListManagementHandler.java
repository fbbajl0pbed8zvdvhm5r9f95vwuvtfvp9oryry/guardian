package net.minecraft.server.dedicated.management.handler;

import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.server.PlayerConfigEntry;
import net.minecraft.server.dedicated.MinecraftDedicatedServer;
import net.minecraft.server.dedicated.management.ManagementConnectionId;
import net.minecraft.server.dedicated.management.ManagementLogger;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.Util;

public class PlayerListManagementHandler {
    private final ManagementLogger logger;
    private final MinecraftDedicatedServer server;

    public PlayerListManagementHandler(MinecraftDedicatedServer server, ManagementLogger logger) {
        this.logger = logger;
        this.server = server;
    }

    public List<ServerPlayerEntity> getPlayerList() {
        return this.server.getPlayerManager().getPlayerList();
    }

    public ServerPlayerEntity getPlayer(UUID uuid) {
        return this.server.getPlayerManager().getPlayer(uuid);
    }

    public CompletableFuture<Optional<PlayerConfigEntry>> getPlayerAsync(Optional<UUID> uuid, Optional<String> name) {
        if (uuid.isPresent()) {
            Optional<PlayerConfigEntry> optional = this.server.getApiServices().nameToIdCache().getByUuid(uuid.get());
            return optional.isPresent()
                ? CompletableFuture.completedFuture(optional)
                : CompletableFuture.<ProfileResult>supplyAsync(
                        () -> this.server.getApiServices().sessionService().fetchProfile(uuid.get(), true), Util.getDownloadWorkerExecutor()
                    )
                    .thenApply(Optional::ofNullable)
                    .thenApply(optionalProfileResult -> optionalProfileResult.map(profileResult -> new PlayerConfigEntry(profileResult.profile())));
        } else {
            return name.isPresent()
                ? CompletableFuture.supplyAsync(() -> this.server.getApiServices().nameToIdCache().findByName(name.get()), Util.getDownloadWorkerExecutor())
                : CompletableFuture.completedFuture(Optional.empty());
        }
    }

    public Optional<ServerPlayerEntity> getPlayer(Optional<UUID> uuid, Optional<String> name) {
        if (uuid.isPresent()) {
            return Optional.ofNullable(this.server.getPlayerManager().getPlayer(uuid.get()));
        } else {
            return name.isPresent() ? Optional.ofNullable(this.server.getPlayerManager().getPlayer(name.get())) : Optional.empty();
        }
    }

    public List<ServerPlayerEntity> getPlayersByIpAddress(String ipAddress) {
        return this.server.getPlayerManager().getPlayersByIp(ipAddress);
    }

    public void removePlayer(ServerPlayerEntity player, ManagementConnectionId remote) {
        this.server.getPlayerManager().remove(player);
        this.logger.logAction(remote, "Remove player '{}'", player.getName().getString());
    }

    public ServerPlayerEntity getPlayer(String name) {
        return this.server.getPlayerManager().getPlayer(name);
    }
}

