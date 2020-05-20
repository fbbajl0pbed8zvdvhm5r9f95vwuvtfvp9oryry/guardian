package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.MineshaftFeature;

public class MineshaftConfiguration implements FeatureConfiguration {
    public static final Codec<MineshaftConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.DOUBLE.fieldOf("probability").forGetter((mineshaftConfiguration) -> {
            return mineshaftConfiguration.probability;
        }), MineshaftFeature.Type.CODEC.fieldOf("type").forGetter((mineshaftConfiguration) -> {
            return mineshaftConfiguration.type;
        })).apply(instance, (BiFunction)(MineshaftConfiguration::new));
    });
    public final double probability;
    public final MineshaftFeature.Type type;

    public MineshaftConfiguration(double d, MineshaftFeature.Type type) {
        this.probability = d;
        this.type = type;
    }
}

