package net.minecraft.world.level.levelgen.feature.configurations;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.function.BiFunction;
import net.minecraft.world.level.levelgen.feature.MineshaftFeature;

public class MineshaftConfiguration implements FeatureConfiguration {
    public static final Codec<MineshaftConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.floatRange(0.0F, 1.0F).fieldOf("probability").forGetter((mineshaftConfiguration) -> {
            return mineshaftConfiguration.probability;
        }), MineshaftFeature.Type.CODEC.fieldOf("type").forGetter((mineshaftConfiguration) -> {
            return mineshaftConfiguration.type;
        })).apply(instance, (BiFunction)(MineshaftConfiguration::new));
    });
    public final float probability;
    public final MineshaftFeature.Type type;

    public MineshaftConfiguration(float f, MineshaftFeature.Type type) {
        this.probability = f;
        this.type = type;
    }
}

