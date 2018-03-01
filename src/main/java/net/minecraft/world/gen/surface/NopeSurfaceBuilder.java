package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class NopeSurfaceBuilder implements SurfaceBuilder<SurfaceBuilderConfiguration> {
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
    }
}

