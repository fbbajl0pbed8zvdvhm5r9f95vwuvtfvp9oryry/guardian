package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.unmapped.C_9291716;
import net.minecraft.world.gen.Configuration;

public class ProbabilityFeatureConfiguration implements C_9291716, Configuration {
    public final float probability;

    public ProbabilityFeatureConfiguration(float f) {
        this.probability = f;
    }

    @Override
    public <T> Dynamic<T> m_0420110(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("probability"), dynamicOps.createFloat(this.probability)))
        );
    }

    public static <T> ProbabilityFeatureConfiguration m_6741568(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        return new ProbabilityFeatureConfiguration(f);
    }
}

