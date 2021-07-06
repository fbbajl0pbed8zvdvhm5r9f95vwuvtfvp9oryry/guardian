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

    /**
     * @see net.minecraft.world.level.levelgen.surfacebuilders.SurfaceBuilder#apply(Random, ChunkAccess, Biome, int, int, int, double, BlockState, BlockState, int, int, long)
     */
    public void apply(
        Random random,
        ChunkAccess chunk,
        Biome biome,
        int x,
        int z,
        int height,
        double noise,
        BlockState defaultBlock,
        BlockState defaultFluid,
        int seaLevel,
        int minSurfaceLevel,
        long seed
    ) {
        this.surfaceBuilder.apply(random, chunk, biome, x, z, height, noise, defaultBlock, defaultFluid, seaLevel, minSurfaceLevel, seed, this.config);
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

