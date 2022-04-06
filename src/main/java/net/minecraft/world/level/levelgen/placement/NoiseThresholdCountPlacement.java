package net.minecraft.world.level.levelgen.placement;

import com.mojang.datafixers.util.Function3;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;

public class NoiseThresholdCountPlacement extends RepeatingPlacement {
    public static final Codec<NoiseThresholdCountPlacement> CODEC = RecordCodecBuilder.create((instance) -> {
        return instance.group(Codec.DOUBLE.fieldOf("noise_level").forGetter((noiseThresholdCountPlacement) -> {
            return noiseThresholdCountPlacement.noiseLevel;
        }), Codec.INT.fieldOf("below_noise").forGetter((noiseThresholdCountPlacement) -> {
            return noiseThresholdCountPlacement.belowNoise;
        }), Codec.INT.fieldOf("above_noise").forGetter((noiseThresholdCountPlacement) -> {
            return noiseThresholdCountPlacement.aboveNoise;
        })).apply(instance, (Function3)(NoiseThresholdCountPlacement::new));
    });
    private final double noiseLevel;
    private final int belowNoise;
    private final int aboveNoise;

    private NoiseThresholdCountPlacement(double d, int i, int j) {
        this.noiseLevel = d;
        this.belowNoise = i;
        this.aboveNoise = j;
    }

    public static NoiseThresholdCountPlacement of(double d, int i, int j) {
        return new NoiseThresholdCountPlacement(d, i, j);
    }

    protected int count(RandomSource randomSource, BlockPos blockPos) {
        double d = Biome.BIOME_INFO_NOISE.getValue((double)blockPos.getX() / 200.0, (double)blockPos.getZ() / 200.0, false);
        return d < this.noiseLevel ? this.belowNoise : this.aboveNoise;
    }

    public PlacementModifierType<?> type() {
        return PlacementModifierType.NOISE_THRESHOLD_COUNT;
    }
}

