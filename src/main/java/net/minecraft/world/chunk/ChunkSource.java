package net.minecraft.world.chunk;

import javax.annotation.Nullable;

public interface ChunkSource {
    @Nullable
    WorldChunk getLoadedChunk(int i, int j);

    WorldChunk getChunk(int i, int j);

    boolean tick();

    String getDebugInfo();

    boolean doesChunkExist(int i, int j);
}

