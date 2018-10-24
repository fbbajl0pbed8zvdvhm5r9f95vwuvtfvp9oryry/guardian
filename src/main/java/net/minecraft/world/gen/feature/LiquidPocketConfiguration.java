package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class LiquidPocketConfiguration implements Configuration {
    public final boolean avoidAir;

    public LiquidPocketConfiguration(boolean bl) {
        this.avoidAir = bl;
    }

    public static <T> LiquidPocketConfiguration m_19137693(Dynamic<T> dynamic) {
        boolean bl = dynamic.getBoolean("inside_rock", false);
        return new LiquidPocketConfiguration(bl);
    }
}

