package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class ProbabilityFeatureConfiguration implements Configuration {
    public final float probability;

    public ProbabilityFeatureConfiguration(float f) {
        this.probability = f;
    }
}

