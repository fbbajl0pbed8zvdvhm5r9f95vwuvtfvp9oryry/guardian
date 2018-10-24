package net.minecraft.world.gen.feature;

import com.mojang.datafixers.Dynamic;
import net.minecraft.unmapped.C_94348168;
import net.minecraft.world.gen.Configuration;

public class ProbabilityFeatureConfiguration implements C_94348168, Configuration {
    public final float probability;

    public ProbabilityFeatureConfiguration(float f) {
        this.probability = f;
    }

    public static <T> ProbabilityFeatureConfiguration m_03790762(Dynamic<T> dynamic) {
        float f = dynamic.getFloat("probability", 0.0F);
        return new ProbabilityFeatureConfiguration(f);
    }
}

