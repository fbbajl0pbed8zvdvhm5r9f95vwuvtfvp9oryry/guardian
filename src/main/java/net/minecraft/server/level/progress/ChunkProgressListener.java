package net.minecraft.server.level.progress;

import javax.annotation.Nullable;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkStatus;

public interface ChunkProgressListener {
    void updateSpawnPos(ChunkPos center);

    void onStatusChange(ChunkPos chunkPosition, @Nullable ChunkStatus newStatus);

    void start();

    void stop();
}

