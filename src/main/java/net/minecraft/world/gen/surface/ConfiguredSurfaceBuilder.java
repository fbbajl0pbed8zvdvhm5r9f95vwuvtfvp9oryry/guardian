package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class ConfiguredSurfaceBuilder<C extends SurfaceBuilderConfiguration> implements SurfaceBuilder<BaseSurfaceBuilderConfiguration> {
    private final SurfaceBuilder<C> builder;
    private final C config;

    public ConfiguredSurfaceBuilder(SurfaceBuilder<C> surfaceBuilder, C surfaceBuilderConfiguration) {
        this.builder = surfaceBuilder;
        this.config = surfaceBuilderConfiguration;
    }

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
        this.builder.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, this.config);
    }

    @Override
    public void prepare(long l) {
        this.builder.prepare(l);
    }

    public C getConfig() {
        return this.config;
    }
}

