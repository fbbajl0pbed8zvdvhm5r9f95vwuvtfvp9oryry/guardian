package net.minecraft.world.gen.feature;

import net.minecraft.fluid.Fluid;
import net.minecraft.world.gen.Configuration;

public class LiquidFallConfiguration implements Configuration {
    public final Fluid liquid;

    public LiquidFallConfiguration(Fluid fluid) {
        this.liquid = fluid;
    }
}

