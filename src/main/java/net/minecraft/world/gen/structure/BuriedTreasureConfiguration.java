package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
import net.minecraft.world.gen.Configuration;

public class BuriedTreasureConfiguration implements Configuration {
    public final float probability;

    public BuriedTreasureConfiguration(float f) {
        this.probability = f;
    }

    public static <T> BuriedTreasureConfiguration m_60693322(Dynamic<T> dynamic) {
        float f = dynamic.getFloat("probability", 0.0F);
        return new BuriedTreasureConfiguration(f);
    }
}

