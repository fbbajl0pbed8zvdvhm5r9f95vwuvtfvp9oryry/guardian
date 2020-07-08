package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.levelgen.feature.configurations.DecoratorConfiguration;

public class NoiseCountFactorDecoratorConfiguration implements DecoratorConfiguration {
    public static final Codec<NoiseCountFactorDecoratorConfiguration> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.INT.fieldOf("noise_to_count_ratio").forGetter((noiseCountFactorDecoratorConfiguration) -> {
            return noiseCountFactorDecoratorConfiguration.noiseToCountRatio;
        }), Codec.DOUBLE.fieldOf("noise_factor").forGetter((noiseCountFactorDecoratorConfiguration) -> {
            return noiseCountFactorDecoratorConfiguration.noiseFactor;
        }), Codec.DOUBLE.fieldOf("noise_offset").orElse(0.0).forGetter((noiseCountFactorDecoratorConfiguration) -> {
            return noiseCountFactorDecoratorConfiguration.noiseOffset;
        })).apply(instance, (Function3)(NoiseCountFactorDecoratorConfiguration::new));
    });
    public final int noiseToCountRatio;
    public final double noiseFactor;
    public final double noiseOffset;

    public NoiseCountFactorDecoratorConfiguration(int i, double d, double e) {
        this.noiseToCountRatio = i;
        this.noiseFactor = d;
        this.noiseOffset = e;
    }
}

