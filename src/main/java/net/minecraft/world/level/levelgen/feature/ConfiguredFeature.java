package net.minecraft.world.level.levelgen.feature;

import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import java.util.List;
import java.util.Objects;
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
    public static final Codec<ConfiguredFeature<?, ?>> DIRECT_CODEC = Registry.FEATURE
        .dispatch(configuredFeature -> configuredFeature.feature, Feature::configuredCodec);
    public static final Codec<Supplier<ConfiguredFeature<?, ?>>> CODEC = RegistryFileCodec.create(Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC);
    public static final Codec<List<Supplier<ConfiguredFeature<?, ?>>>> LIST_CODEC = RegistryFileCodec.homogeneousList(
        Registry.CONFIGURED_FEATURE_REGISTRY, DIRECT_CODEC
    );
    public static final Logger LOGGER = LogManager.getLogger();
    public final F feature;
    public final FC config;

    public ConfiguredFeature(F feature, FC config) {
        this.feature = feature;
        this.config = config;
    }

    public F feature() {
        return this.feature;
    }

    public FC config() {
        return this.config;
    }

    public ConfiguredFeature<?, ?> decorated(ConfiguredDecorator<?> decorator) {
        return Feature.DECORATED.configured(new DecoratedFeatureConfiguration(() -> this, decorator));
    }

    public WeightedConfiguredFeature weighted(float chance) {
        return new WeightedConfiguredFeature(this, chance);
    }

    public boolean place(WorldGenLevel reader, ChunkGenerator chunkGenerator, Random random, BlockPos pos) {
        return this.feature.place(new FeaturePlaceContext<>(reader, chunkGenerator, random, pos, this.config));
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(Stream.of(this), this.config.getFeatures());
    }

    @Override
    public String toString() {
        return BuiltinRegistries.CONFIGURED_FEATURE
            .getResourceKey(this)
            .map(Objects::toString)
            .orElseGet(() -> DIRECT_CODEC.encodeStart(JsonOps.INSTANCE, this).toString());
    }
}

