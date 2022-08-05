package net.minecraft.world.level.chunk;

import java.io.IOException;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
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
     * @return {@code true} if a chunk is loaded at the provided position, without forcing a chunk load.
     */
    public boolean hasChunk(int chunkX, int chunkZ) {
        return this.getChunk(chunkX, chunkZ, ChunkStatus.FULL, false) != null;
    }

    /**
     * Gets the chunk at the provided position, if it exists.
     * Note: This method <strong>can deadlock</strong> when called from within an existing chunk load, as it will be stuck waiting for the current chunk to load!
     * 
     * @param load If this should force a chunk load. When {@code false}, this will return null if the chunk is not loaded.
     */
    @Nullable
    public abstract ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus requiredStatus, boolean load);

    public abstract void tick(BooleanSupplier hasTimeLeft, boolean tickChunks);

    /**
     * @return A human-readable string representing data about this chunk source.
     */
    public abstract String gatherStats();

    public abstract int getLoadedChunksCount();

    @Override
    public void close() throws IOException {
    }

    public abstract LevelLightEngine getLightEngine();

    public void setSpawnSettings(boolean hostile, boolean peaceful) {
    }

    public void updateChunkForced(ChunkPos pos, boolean add) {
    }
}

