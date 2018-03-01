package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public interface SurfaceBuilder<C extends SurfaceBuilderConfiguration> {
    void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m, C surfaceBuilderConfiguration);

    default void placeBedrock(Random random, ChunkAccess chunkAccess, BlockPos.Mutable mutable, int i, int j) {
        for (int k = 5; k >= 0; k--) {
            if (k <= random.nextInt(5)) {
                chunkAccess.setBlockState(mutable.set(i, k, j), Blocks.BEDROCK.defaultState());
            }
        }
    }
}

