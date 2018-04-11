package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class SeaGrassConfiguration implements Configuration {
    public final int count;
    public final double tallProbability;

    public SeaGrassConfiguration(int i, double d) {
        this.count = i;
        this.tallProbability = d;
    }
}

