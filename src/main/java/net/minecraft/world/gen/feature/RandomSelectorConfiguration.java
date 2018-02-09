package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class RandomSelectorConfiguration implements Configuration {
    public final Feature<?>[] features;
    public final Configuration[] configs;
    public final float[] weights;
    public final Feature<?> defaultFeature;
    public final Configuration defaultConfig;

    public <FC extends Configuration> RandomSelectorConfiguration(
        Feature<?>[] features, Configuration[] configurations, float[] fs, Feature<FC> feature, FC configuration
    ) {
        this.features = features;
        this.configs = configurations;
        this.weights = fs;
        this.defaultFeature = feature;
        this.defaultConfig = configuration;
    }
}

