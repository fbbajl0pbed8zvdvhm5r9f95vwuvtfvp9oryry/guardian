package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;

public class CountFeatureConfiguration implements FeatureConfiguration {
    public static final Codec<CountFeatureConfiguration> CODEC;
    public final int count;

    public CountFeatureConfiguration(int i) {
        this.count = i;
    }

    static {
        CODEC = Codec.INT.fieldOf("count").xmap(CountFeatureConfiguration::new, (countFeatureConfiguration) -> {
            return countFeatureConfiguration.count;
        }).codec();
    }
}

