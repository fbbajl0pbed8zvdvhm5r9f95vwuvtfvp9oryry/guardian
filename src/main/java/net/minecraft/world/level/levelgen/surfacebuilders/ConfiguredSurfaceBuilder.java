package net.minecraft.world.level.levelgen.surfacebuilders;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ConfiguredSurfaceBuilder<SC extends SurfaceBuilderConfiguration> {
    public static final Codec<ConfiguredSurfaceBuilder<?>> DIRECT_CODEC = Registry.SURFACE_BUILDER
        .dispatch(config -> config.surfaceBuilder, SurfaceBuilder::configuredCodec);
    public static final Codec<Supplier<ConfiguredSurfaceBuilder<?>>> CODEC = RegistryFileCodec.create(
        Registry.CONFIGURED_SURFACE_BUILDER_REGISTRY, DIRECT_CODEC
    );
    public final SurfaceBuilder<SC> surfaceBuilder;
    public final SC config;

    public ConfiguredSurfaceBuilder(SurfaceBuilder<SC> surfaceBuilder, SC config) {
        this.surfaceBuilder = surfaceBuilder;
        this.config = config;
    }

    public void apply(
        Random random, ChunkAccess chunkAccess, Biome biome, int i, int j, int k, double d, BlockState blockState, BlockState blockState2, int l, long m
    ) {
        this.surfaceBuilder.apply(random, chunkAccess, biome, i, j, k, d, blockState, blockState2, l, m, this.config);
    }

    /**
     * @see net.minecraft.world.level.levelgen.surfacebuilders.SurfaceBuilder#initNoise(long)
     */
    public void initNoise(long seed) {
        this.surfaceBuilder.initNoise(seed);
    }

    public SC config() {
        return this.config;
    }
}

