package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class RandomRandomSelectorConfiguration implements Configuration {
    public final Feature<?>[] features;
    public final Configuration[] configs;
    public final int count;

    public RandomRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations, int i) {
        this.features = features;
        this.configs = configurations;
        this.count = i;
    }
}

