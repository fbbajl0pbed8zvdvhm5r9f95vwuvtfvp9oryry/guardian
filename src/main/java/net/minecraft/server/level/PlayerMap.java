package net.minecraft.server.level;

import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanOpenHashMap;
import java.util.stream.Stream;

public final class PlayerMap {
    private final Object2BooleanMap<ServerPlayer> players = new Object2BooleanOpenHashMap<>();

    public Stream<ServerPlayer> getPlayers(long chunkPos) {
        return this.players.keySet().stream();
    }

    public void addPlayer(long chunkPos, ServerPlayer player, boolean canGenerateChunks) {
        this.players.put(player, canGenerateChunks);
    }

    public void removePlayer(long chunkPos, ServerPlayer player) {
        this.players.removeBoolean(player);
    }

    public void ignorePlayer(ServerPlayer player) {
        this.players.replace(player, true);
    }

    public void unIgnorePlayer(ServerPlayer player) {
        this.players.replace(player, false);
    }

    public boolean ignoredOrUnknown(ServerPlayer player) {
        return this.players.getOrDefault(player, true);
    }

    public boolean ignored(ServerPlayer player) {
        return this.players.getBoolean(player);
    }

    public void updatePlayer(long oldChunkPos, long newChunkPos, ServerPlayer player) {
    }
}

