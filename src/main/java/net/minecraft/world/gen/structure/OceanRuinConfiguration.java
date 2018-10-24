package net.minecraft.world.gen.structure;

import com.mojang.datafixers.Dynamic;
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

    public static <T> OceanRuinConfiguration m_95385570(Dynamic<T> dynamic) {
        OceanRuinStructure.Type type = OceanRuinStructure.Type.m_89899097(dynamic.getString("biome_temp", ""));
        float f = dynamic.getFloat("large_probability", 0.0F);
        float g = dynamic.getFloat("cluster_probability", 0.0F);
        return new OceanRuinConfiguration(type, f, g);
    }
}

