package net.minecraft.world.gen.structure;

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
}

