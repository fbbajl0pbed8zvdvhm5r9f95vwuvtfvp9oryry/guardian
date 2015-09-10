package net.minecraft.world.chunk;

public interface ChunkSource {
    WorldChunk getLoadedChunk(int i, int j);

    WorldChunk getChunk(int i, int j);

    boolean tick();

    String getDebugInfo();
}

