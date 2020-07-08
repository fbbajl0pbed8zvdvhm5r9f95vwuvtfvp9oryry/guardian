package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.structure.OceanRuinFeature;

public class OceanRuinConfiguration implements FeatureConfiguration {
    public static final Codec<OceanRuinConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(OceanRuinFeature.Type.CODEC.fieldOf("biome_temp").forGetter((oceanRuinConfiguration) -> {
            return oceanRuinConfiguration.biomeTemp;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("large_probability").forGetter((oceanRuinConfiguration) -> {
            return oceanRuinConfiguration.largeProbability;
        }), Codec.floatRange(0.0F, 1.0F).fieldOf("cluster_probability").forGetter((oceanRuinConfiguration) -> {
            return oceanRuinConfiguration.clusterProbability;
        })).apply(instance, (Function3)(OceanRuinConfiguration::new));
    });
    public final OceanRuinFeature.Type biomeTemp;
    public final float largeProbability;
    public final float clusterProbability;

    public OceanRuinConfiguration(OceanRuinFeature.Type type, float f, float g) {
        this.biomeTemp = type;
        this.largeProbability = f;
        this.clusterProbability = g;
    }
}

