package net.minecraft.world.gen.structure;

import net.minecraft.world.gen.Configuration;

public class MineshaftConfiguration implements Configuration {
    public final double probability;
    public final MineshaftStructure.Variant variant;

    public MineshaftConfiguration(double d, MineshaftStructure.Variant variant) {
        this.probability = d;
        this.variant = variant;
    }
}

