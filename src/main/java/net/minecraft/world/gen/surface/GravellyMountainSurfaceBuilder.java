package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class GravellyMountainSurfaceBuilder implements SurfaceBuilder {
    @Override
    public void build(Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, int l, long m) {
        if (d < -1.0 || d > 2.0) {
            Biome.GRAVEL_SURFACE_BUILDER_CONFIG.build(random, chunkAccess, biome, i, j, k, d, l, m);
        } else if (d > 1.0) {
            Biome.STONE_SURFACE_BUILDER_CONFIG.build(random, chunkAccess, biome, i, j, k, d, l, m);
        } else {
            Biome.GRASS_SURFACE_BUILDER_CONFIG.build(random, chunkAccess, biome, i, j, k, d, l, m);
        }
    }
}

