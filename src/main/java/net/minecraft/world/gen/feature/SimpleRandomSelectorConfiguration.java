package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class SimpleRandomSelectorConfiguration implements Configuration {
    public final Feature<?>[] features;
    public final Configuration[] configs;

    public SimpleRandomSelectorConfiguration(Feature<?>[] features, Configuration[] configurations) {
        this.features = features;
        this.configs = configurations;
    }
}

