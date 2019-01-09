package net.minecraft.world.gen.feature;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.unmapped.C_94348168;
import net.minecraft.world.gen.Configuration;

public class ProbabilityFeatureConfiguration implements C_94348168, Configuration {
    public final float probability;

    public ProbabilityFeatureConfiguration(float f) {
        this.probability = f;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps, dynamicOps.createMap(ImmutableMap.of(dynamicOps.createString("probability"), dynamicOps.createFloat(this.probability)))
        );
    }

    public static <T> ProbabilityFeatureConfiguration m_03790762(Dynamic<T> dynamic) {
        float f = dynamic.get("probability").asFloat(0.0F);
        return new ProbabilityFeatureConfiguration(f);
    }
}

