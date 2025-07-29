package net.minecraft.server.level.progress;

import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;

public interface ChunkLoadStatusView {
    void moveTo(ResourceKey<Level> resourceKey, ChunkPos chunkPos);

    @Nullable
    ChunkStatus get(int i, int j);

    int radius();
}

