package net.minecraft.world.gen.structure;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.types.DynamicOps;
import net.minecraft.world.gen.Configuration;

public class OceanRuinConfiguration implements Configuration {
    public final OceanRuinStructure.Type type;
    public final float largeProbability;
    public final float clusterProbability;

    public OceanRuinConfiguration(OceanRuinStructure.Type type, float f, float g) {
        this.type = type;
        this.largeProbability = f;
        this.clusterProbability = g;
    }

    @Override
    public <T> Dynamic<T> m_80269572(DynamicOps<T> dynamicOps) {
        return new Dynamic<>(
            dynamicOps,
            dynamicOps.createMap(
                ImmutableMap.of(
                    dynamicOps.createString("biome_temp"),
                    dynamicOps.createString(this.type.m_17212088()),
                    dynamicOps.createString("large_probability"),
                    dynamicOps.createFloat(this.largeProbability),
                    dynamicOps.createString("cluster_probability"),
                    dynamicOps.createFloat(this.clusterProbability)
                )
            )
        );
    }

    public static <T> OceanRuinConfiguration m_95385570(Dynamic<T> dynamic) {
        OceanRuinStructure.Type type = OceanRuinStructure.Type.m_89899097(dynamic.get("biome_temp").asString(""));
        float f = dynamic.get("large_probability").asFloat(0.0F);
        float g = dynamic.get("cluster_probability").asFloat(0.0F);
        return new OceanRuinConfiguration(type, f, g);
    }
}

