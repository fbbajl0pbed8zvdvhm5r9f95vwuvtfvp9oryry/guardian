package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.WeightedPlacedFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RandomFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<RandomFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.apply2(RandomFeatureConfiguration::new, WeightedPlacedFeature.CODEC.listOf().fieldOf("features").forGetter((randomFeatureConfiguration) -> {
            return randomFeatureConfiguration.features;
        }), PlacedFeature.CODEC.fieldOf("default").forGetter((randomFeatureConfiguration) -> {
            return randomFeatureConfiguration.defaultFeature;
        }));
    });
    public final List<WeightedPlacedFeature> features;
    public final Supplier<PlacedFeature> defaultFeature;

    public RandomFeatureConfiguration(List<WeightedPlacedFeature> list, PlacedFeature placedFeature) {
        this(list, () -> {
            return placedFeature;
        });
    }

    private RandomFeatureConfiguration(List<WeightedPlacedFeature> list, Supplier<PlacedFeature> supplier) {
        this.features = list;
        this.defaultFeature = supplier;
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(this.features.stream().flatMap((weightedPlacedFeature) -> {
            return ((PlacedFeature)weightedPlacedFeature.feature.get()).getFeatures();
        }), ((PlacedFeature)this.defaultFeature.get()).getFeatures());
    }
}

