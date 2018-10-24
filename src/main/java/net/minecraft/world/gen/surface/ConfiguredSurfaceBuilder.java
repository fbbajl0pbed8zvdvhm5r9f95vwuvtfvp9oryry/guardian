package net.minecraft.world.gen.surface;

import java.util.Random;
import net.minecraft.block.state.BlockState;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.ChunkAccess;

public class ConfiguredSurfaceBuilder<SC extends SurfaceBuilderConfiguration> {
    public final SurfaceBuilder<SC> builder;
    public final SC config;

    public ConfiguredSurfaceBuilder(SurfaceBuilder<SC> surfaceBuilder, SC surfaceBuilderConfiguration) {
        this.builder = surfaceBuilder;
        this.config = surfaceBuilderConfiguration;
    }

    public void m_07433914(
        Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m
    ) {
        this.builder.build(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, this.config);
    }

    public void m_16373991(long l) {
        this.builder.prepare(l);
    }

    public SC getConfig() {
        return this.config;
    }
}

