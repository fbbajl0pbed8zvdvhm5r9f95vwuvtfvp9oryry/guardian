package net.minecraft.world.chunk;

import java.util.List;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.ProgressListener;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public interface ChunkSource {
    boolean hasChunk(int i, int j);

    WorldChunk getChunk(int i, int j);

    WorldChunk getChunk(BlockPos blockPos);

    void populateChunk(ChunkSource chunkSource, int i, int j);

    boolean populateChunkAfterTerrain(ChunkSource chunkSource, WorldChunk worldChunk, int i, int j);

    boolean save(boolean bl, ProgressListener progressListener);

    boolean tick();

    boolean shouldSave();

    String getDebugInfo();

    List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos);

    BlockPos findNearestStructure(World world, String string, BlockPos blockPos);

    int size();

    void placeStructures(WorldChunk worldChunk, int i, int j);

    void flush();
}

