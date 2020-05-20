package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;

public class FeatureRadiusConfiguration implements FeatureConfiguration {
    public static final Codec<FeatureRadiusConfiguration> CODEC;
    public final int radius;

    public FeatureRadiusConfiguration(int i) {
        this.radius = i;
    }

    static {
        CODEC = Codec.INT.fieldOf("radius").xmap(FeatureRadiusConfiguration::new, (featureRadiusConfiguration) -> {
            return featureRadiusConfiguration.radius;
        }).codec();
    }
}

