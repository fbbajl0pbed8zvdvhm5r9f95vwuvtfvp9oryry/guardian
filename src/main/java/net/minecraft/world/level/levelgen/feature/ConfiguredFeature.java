package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.data.BuiltinRegistries;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Decoratable;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratedFeatureConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.placement.ConfiguredDecorator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ConfiguredFeature<FC extends FeatureConfiguration, F extends Feature<FC>> implements Decoratable<ConfiguredFeature<?, ?>> {
    public static final Codec<ConfiguredFeature<?, ?>> DIRECT_CODEC;
    public static final Codec<Supplier<ConfiguredFeature<?, ?>>> CODEC;
    public static final Codec<List<Supplier<ConfiguredFeature<?, ?>>>> LIST_CODEC;
    public static final Logger LOGGER;
    public final F feature;
    public final FC config;

    public ConfiguredFeature(F feature, FC featureConfiguration) {
        this.feature = feature;
        this.config = featureConfiguration;
    }

    public F feature() {
        return this.feature;
    }

    public FC config() {
        return this.config;
    }

    public ConfiguredFeature<?, ?> decorated(ConfiguredDecorator<?> configuredDecorator) {
        return Feature.DECORATED.configured(new DecoratedFeatureConfiguration(() -> {
            return this;
        }, configuredDecorator));
    }

    public WeightedConfiguredFeature weighted(float f) {
        return new WeightedConfiguredFeature(this, f);
    }

    public boolean place(WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos) {
        return this.feature.place(new FeaturePlaceContext(Optional.empty(), worldGenLevel, chunkGenerator, random, blockPos, this.config));
    }

    public boolean placeWithBiomeCheck(Optional<ConfiguredFeature<?, ?>> optional, WorldGenLevel worldGenLevel, ChunkGenerator chunkGenerator, Random random, BlockPos blockPos) {
        return this.feature.place(new FeaturePlaceContext(optional, worldGenLevel, chunkGenerator, random, blockPos, this.config));
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(Stream.of(this), this.config.getFeatures());
    }

    public String toString() {
        return (String)BuiltinRegistries.CONFIGURED_FEATURE.getResourceKey(this).map(Objects::toString).orElseGet(() -> {
            return DIRECT_CODEC.encodeStart(JsonOps.INSTANCE, this).toString();
        });
    }

    static {
        DIRECT_CODEC = Registry.FEATURE.dispatch((configuredFeature) -> {
            return configuredFeature.feature;
        }, Feature::configuredCodec);
        CODEC = RegistryFileCodec.create(Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC);
        LIST_CODEC = RegistryFileCodec.homogeneousList(Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC);
        LOGGER = LogManager.getLogger();
    }
}

