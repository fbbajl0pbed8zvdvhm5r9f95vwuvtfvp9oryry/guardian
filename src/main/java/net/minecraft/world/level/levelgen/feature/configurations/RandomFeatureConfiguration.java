package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.WeightedConfiguredFeature;

public class RandomFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<RandomFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.apply2(RandomFeatureConfiguration::new, WeightedConfiguredFeature.CODEC.listOf().fieldOf("features").forGetter((randomFeatureConfiguration) -> {
            return randomFeatureConfiguration.features;
        }), ConfiguredFeature.CODEC.fieldOf("default").forGetter((randomFeatureConfiguration) -> {
            return randomFeatureConfiguration.defaultFeature;
        }));
    });
    public final List<WeightedConfiguredFeature> features;
    public final Supplier<ConfiguredFeature<?, ?>> defaultFeature;

    public RandomFeatureConfiguration(List<WeightedConfiguredFeature> list, ConfiguredFeature<?, ?> configuredFeature) {
        this(list, () -> {
            return configuredFeature;
        });
    }

    private RandomFeatureConfiguration(List<WeightedConfiguredFeature> list, Supplier<ConfiguredFeature<?, ?>> supplier) {
        this.features = list;
        this.defaultFeature = supplier;
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(this.features.stream().flatMap((weightedConfiguredFeature) -> {
            return ((ConfiguredFeature)weightedConfiguredFeature.feature.get()).getFeatures();
        }), ((ConfiguredFeature)this.defaultFeature.get()).getFeatures());
    }
}

