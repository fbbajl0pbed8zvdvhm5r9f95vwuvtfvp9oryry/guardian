package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;

public class SeagrassFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<SeagrassFeatureConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("count").forGetter((seagrassFeatureConfiguration) -> {
            return seagrassFeatureConfiguration.count;
        }), Codec.DOUBLE.fieldOf("probability").forGetter((seagrassFeatureConfiguration) -> {
            return seagrassFeatureConfiguration.tallSeagrassProbability;
        })).apply(instance, (BiFunction)(SeagrassFeatureConfiguration::new));
    });
    public final int count;
    public final double tallSeagrassProbability;

    public SeagrassFeatureConfiguration(int i, double d) {
        this.count = i;
        this.tallSeagrassProbability = d;
    }
}

