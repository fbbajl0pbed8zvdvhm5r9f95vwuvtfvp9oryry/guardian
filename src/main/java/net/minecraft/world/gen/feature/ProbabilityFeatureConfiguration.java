package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.unmapped.C_9291716;
import net.minecraft.world.gen.Configuration;

public class ProbabilityFeatureConfiguration implements C_9291716, Configuration {
    public final float probability;

    public ProbabilityFeatureConfiguration(float f) {
        this.probability = f;
    }

    public static <T> ProbabilityFeatureConfiguration m_6741568(Dynamic<T> dynamic) {
        float f = dynamic.getFloat("probability", 0.0F);
        return new ProbabilityFeatureConfiguration(f);
    }
}

