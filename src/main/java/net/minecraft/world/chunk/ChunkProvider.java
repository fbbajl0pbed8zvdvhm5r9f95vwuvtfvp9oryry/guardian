package net.minecraft.world.chunk;

import java.util.List;
import net.minecraft.entity.EntityCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public interface ChunkProvider {
    boolean chunkExists(int x, int z);

    Chunk getChunk(int x, int z);

    Chunk getOrGenerateChunk(int x, int z);

    void decorateChunk(ChunkProvider provider, int x, int z);

    boolean saveChunks(boolean saveEntities, ProgressListener progressListener);

    boolean tickChunks();

    boolean isSavingEnabled();

    String getChunkProviderName();

    List method_3865(EntityCategory entityCategory, int i, int j, int k);

    Vec3i getFeatureLocation(World world, String featureName, int startX, int startY, int startZ);

    int getLoadedChunksCount();

    void method_4702(int i, int j);

    void flushChunks();
}

