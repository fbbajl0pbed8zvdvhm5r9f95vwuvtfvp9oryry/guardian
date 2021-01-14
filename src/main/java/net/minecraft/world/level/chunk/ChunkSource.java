package net.minecraft.world.level.chunk;

import java.io.IOException;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.lighting.LevelLightEngine;

public abstract class ChunkSource implements LightChunkGetter, AutoCloseable {
    @Nullable
    public LevelChunk getChunk(int chunkX, int chunkZ, boolean load) {
        return (LevelChunk)this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, load);
    }

    @Nullable
    public LevelChunk getChunkNow(int chunkX, int chunkZ) {
        return this.getChunk(chunkX, chunkZ, false);
    }

    @Nullable
    @Override
    public BlockGetter getChunkForLighting(int chunkX, int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.EMPTY, false);
    }

    /**
     * Checks to see if a chunk exists at x, z
     */
    public boolean hasChunk(int x, int z) {
        return this.getChunk(x, z, ChunkStatus.FULL, false) != null;
    }

    @Nullable
    public abstract ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus requiredStatus, boolean load);

    /**
     * Converts the instance data to a readable string.
     */
    public abstract String gatherStats();

    @Override
    public void close() throws IOException {
    }

    public abstract LevelLightEngine getLightEngine();

    public void setSpawnSettings(boolean hostile, boolean peaceful) {
    }

    public void updateChunkForced(ChunkPos pos, boolean add) {
    }

    public boolean isEntityTickingChunk(Entity entity) {
        return true;
    }

    public boolean isEntityTickingChunk(ChunkPos chunkPos) {
        return true;
    }

    public boolean isTickingChunk(BlockPos blockPos) {
        return true;
    }
}

