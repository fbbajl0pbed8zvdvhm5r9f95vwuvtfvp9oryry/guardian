package net.minecraft.world.gen.feature;

import net.minecraft.world.gen.Configuration;

public class LiquidPocketConfiguration implements Configuration {
    public final boolean avoidAir;

    public LiquidPocketConfiguration(boolean bl) {
        this.avoidAir = bl;
    }
}

