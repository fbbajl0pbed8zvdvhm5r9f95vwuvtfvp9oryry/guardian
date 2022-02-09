package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;

public class RandomBooleanFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<RandomBooleanFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(PlacedFeature.CODEC.fieldOf("feature_true").forGetter((randomBooleanFeatureConfiguration) -> {
            return randomBooleanFeatureConfiguration.featureTrue;
        }), PlacedFeature.CODEC.fieldOf("feature_false").forGetter((randomBooleanFeatureConfiguration) -> {
            return randomBooleanFeatureConfiguration.featureFalse;
        })).apply(instance, (BiFunction)(RandomBooleanFeatureConfiguration::new));
    });
    public final Holder<PlacedFeature> featureTrue;
    public final Holder<PlacedFeature> featureFalse;

    public RandomBooleanFeatureConfiguration(Holder<PlacedFeature> holder, Holder<PlacedFeature> holder2) {
        this.featureTrue = holder;
        this.featureFalse = holder2;
    }

    public Stream<ConfiguredFeature<?, ?>> getFeatures() {
        return Stream.concat(((PlacedFeature)this.featureTrue.value()).getFeatures(), ((PlacedFeature)this.featureFalse.value()).getFeatures());
    }
}

