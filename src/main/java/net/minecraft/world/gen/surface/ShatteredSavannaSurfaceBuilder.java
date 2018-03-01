package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class ShatteredSavannaSurfaceBuilder implements SurfaceBuilder<SurfaceBuilderConfiguration> {
    @Override
    public void build(
        Random random,
        ChunkAccess chunkAccess,
        Biome biome,
        int i,
        int j,
        int k,
        double d,
        int l,
        long m,
        SurfaceBuilderConfiguration surfaceBuilderConfiguration
    ) {
        if (d > 1.75) {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, l, m, Biome.STONE_SURFACE_BUILDER_CONFIG);
        } else if (d > -0.5) {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, l, m, Biome.COARSE_DIRT_SURFACE_BUILDER_CONFIG);
        } else {
            Biome.DEFAULT_SURFACE_BUILDER.build(random, chunkAccess, biome, i, j, k, d, l, m, Biome.GRASS_SURFACE_BUILDER_CONFIG);
        }
    }
}

