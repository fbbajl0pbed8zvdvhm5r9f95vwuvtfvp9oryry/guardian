package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

public class RandomRandomFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<RandomRandomFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(ConfiguredFeature.CODEC.listOf().fieldOf("features").forGetter((randomRandomFeatureConfiguration) -> {
            return randomRandomFeatureConfiguration.features;
        }), Codec.INT.fieldOf("count").withDefault((int)0).forGetter((randomRandomFeatureConfiguration) -> {
            return randomRandomFeatureConfiguration.count;
        })).apply(instance, (BiFunction)(RandomRandomFeatureConfiguration::new));
    });
    public final List<ConfiguredFeature<?, ?>> features;
    public final int count;

    public RandomRandomFeatureConfiguration(List<ConfiguredFeature<?, ?>> list, int i) {
        this.features = list;
        this.count = i;
    }
}

