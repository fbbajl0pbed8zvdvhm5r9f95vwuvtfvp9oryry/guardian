package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import java.util.Random;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;

public record ConfiguredFeature<FC extends FeatureConfiguration, F extends Feature<FC>>(F feature, FC config) {
    public static final Codec<ConfiguredFeature<?, ?>> DIRECT_CODEC;
    public static final Codec<ConfiguredFeature<?, ?>> NETWORK_CODEC;
    public static final Codec<Holder<ConfiguredFeature<?, ?>>> CODEC;
    public static final Codec<HolderSet<ConfiguredFeature<?, ?>>> LIST_CODEC;

    public ConfiguredFeature(F feature, FC featureConfiguration) {
        this.feature = feature;
        this.config = featureConfiguration;
    }

    public boolean place(WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos) {
        return this.feature.place(this.config, worldGenLevel, chunkGenerator, random, blockPos);
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(Stream.of(this), this.config.getFeatures());
    }

    public String toString() {
        return "Configured: " + this.feature + ": " + this.config;
    }

    public F feature() {
        return this.feature;
    }

    public FC config() {
        return this.config;
    }

    static {
        DIRECT_CODEC = Registry.FEATURE.byNameCodec().dispatch((configuredFeature) -> {
            return configuredFeature.feature;
        }, Feature::configuredCodec);
        NETWORK_CODEC = Codec.unit(() -> {
            return new ConfiguredFeature(Feature.NO_OP, NoneFeatureConfiguration.INSTANCE);
        });
        CODEC = RegistryFileCodec.create(Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC);
        LIST_CODEC = RegistryCodecs.homogeneousList(Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC);
    }
}

