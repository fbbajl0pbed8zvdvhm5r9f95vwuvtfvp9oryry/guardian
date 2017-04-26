package net.minecraft.world.chunk;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.mob.MobCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;

public interface ChunkGenerator {
    WorldChunk generateChunk(int i, int j);

    void populateChunk(int i, int j);

    boolean populateChunkAfterTerrain(WorldChunk worldChunk, int i, int j);

    List<Biome.SpawnEntry> getSpawnEntries(MobCategory mobCategory, BlockPos blockPos);

    @Nullable
    BlockPos findNearestStructure(World world, String string, BlockPos blockPos, boolean bl);

    void placeStructures(WorldChunk worldChunk, int i, int j);

    boolean isInsideStructure(World world, String string, BlockPos blockPos);
}

