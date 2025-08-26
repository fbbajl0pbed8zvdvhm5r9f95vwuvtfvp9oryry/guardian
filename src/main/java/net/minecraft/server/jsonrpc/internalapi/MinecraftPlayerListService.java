package net.minecraft.server.jsonrpc.internalapi;

import com.mojang.authlib.yggdrasil.ProfileResult;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import net.minecraft.Util;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.jsonrpc.JsonRpcLogger;
import net.minecraft.server.jsonrpc.methods.ClientInfo;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;

public class MinecraftPlayerListService {
    private final JsonRpcLogger jsonRpcLogger;
    private final DedicatedServer server;

    public MinecraftPlayerListService(DedicatedServer dedicatedServer, JsonRpcLogger jsonRpcLogger) {
        this.jsonRpcLogger = jsonRpcLogger;
        this.server = dedicatedServer;
    }

    public List<ServerPlayer> getPlayers() {
        return this.server.getPlayerList().getPlayers();
    }

    public ServerPlayer getPlayer(UUID uUID) {
        return this.server.getPlayerList().getPlayer(uUID);
    }

    public CompletableFuture<Optional<NameAndId>> getUser(Optional<UUID> optional, Optional<String> optional2) {
        if (optional.isPresent()) {
            Optional<NameAndId> optional3 = this.server.services().nameToIdCache().get(optional.get());
            return optional3.isPresent()
                ? CompletableFuture.completedFuture(optional3)
                : CompletableFuture.<ProfileResult>supplyAsync(
                        () -> this.server.services().sessionService().fetchProfile(optional.get(), true), Util.nonCriticalIoPool()
                    )
                    .thenApply(Optional::ofNullable)
                    .thenApply(optionalx -> optionalx.map(profileResult -> new NameAndId(profileResult.profile())));
        } else {
            return optional2.isPresent()
                ? CompletableFuture.supplyAsync(() -> this.server.services().nameToIdCache().get(optional2.get()), Util.nonCriticalIoPool())
                : CompletableFuture.completedFuture(Optional.empty());
        }
    }

    public Optional<ServerPlayer> getPlayer(Optional<UUID> optional, Optional<String> optional2) {
        if (optional.isPresent()) {
            return Optional.ofNullable(this.server.getPlayerList().getPlayer(optional.get()));
        } else {
            return optional2.isPresent() ? Optional.ofNullable(this.server.getPlayerList().getPlayerByName(optional2.get())) : Optional.empty();
        }
    }

    public List<ServerPlayer> getPlayersWithAddress(String string) {
        return this.server.getPlayerList().getPlayersWithAddress(string);
    }

    public void remove(ServerPlayer serverPlayer, ClientInfo clientInfo) {
        this.server.getPlayerList().remove(serverPlayer);
        this.jsonRpcLogger.log(clientInfo, "Remove player '{}'", serverPlayer.getName().getString());
    }

    public ServerPlayer getPlayerByName(String string) {
        return this.server.getPlayerList().getPlayerByName(string);
    }
}

