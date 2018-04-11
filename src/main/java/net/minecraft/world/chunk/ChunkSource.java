package net.minecraft.world.chunk;

import javax.annotation.Nullable;

public interface ChunkSource extends AutoCloseable {
    @Nullable
    WorldChunk getLoadedChunk(int i, int j);

    WorldChunk getChunk(int i, int j);

    ChunkAccess getChunkForWorldGen(int i, int j);

    boolean tick();

    String getDebugInfo();

    ChunkGenerator<?> getGenerator();

    boolean doesChunkExist(int i, int j);

    @Override
    default void close() {
    }
}

