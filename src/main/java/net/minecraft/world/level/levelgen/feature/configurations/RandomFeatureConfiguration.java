package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.WeightedConfiguredFeature;

public class RandomFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<RandomFeatureConfiguration> CODEC = RecordCodecBuilder.create(
        instance -> instance.apply2(
            RandomFeatureConfiguration::new,
            WeightedConfiguredFeature.CODEC.listOf().fieldOf("features").forGetter(randomFeatureConfiguration -> randomFeatureConfiguration.features),
            ConfiguredFeature.CODEC.fieldOf("default").forGetter(randomFeatureConfiguration -> randomFeatureConfiguration.defaultFeature)
        )
    );
    public final List<WeightedConfiguredFeature> features;
    public final Supplier<ConfiguredFeature<?, ?>> defaultFeature;

    public RandomFeatureConfiguration(List<WeightedConfiguredFeature> features, ConfiguredFeature<?, ?> defaultFeature) {
        this(features, () -> defaultFeature);
    }

    private RandomFeatureConfiguration(List<WeightedConfiguredFeature> features, Supplier<ConfiguredFeature<?, ?>> defaultFeature) {
        this.features = features;
        this.defaultFeature = defaultFeature;
    }

    @Override
    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(
            this.features.stream().flatMap(weightedConfiguredFeature -> weightedConfiguredFeature.feature.get().getFeatures()),
            this.defaultFeature.get().getFeatures()
        );
    }
}

