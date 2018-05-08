package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class GravellyMountainSurfaceBuilder implements SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        BlockState blockState,
        BlockState blockState2,
        int l,
        long m,
        BaseSurfaceBuilderConfiguration baseSurfaceBuilderConfiguration
    ) {
        if (d < -1.0 || d > 2.0) {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, Biome.GRAVEL_SURFACE_BUILDER_CONFIG);
        } else if (d > 1.0) {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, Biome.STONE_SURFACE_BUILDER_CONFIG);
        } else {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, Biome.GRASS_SURFACE_BUILDER_CONFIG);
        }
    }
}

