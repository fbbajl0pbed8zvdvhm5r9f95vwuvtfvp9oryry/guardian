package net.minecraft.world.level.levelgen.synth;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
import java.util.List;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryFileCodec;
import net.minecraft.world.level.levelgen.RandomSource;

/**
 * This samples the sum of two individual samplers of perlin noise octaves.
 * The input coordinates are scaled by {@link #INPUT_FACTOR}, and the result is scaled by {@link #valueFactor}.
 */
public class NormalNoise {
    private static final double INPUT_FACTOR = 1.0181268882175227;
    private static final double TARGET_DEVIATION = 0.3333333333333333;
    private final double valueFactor;
    private final PerlinNoise first;
    private final PerlinNoise second;

    @Deprecated
    public static NormalNoise createLegacyNetherBiome(RandomSource randomSource, NormalNoise.NoiseParameters noiseParameters) {
        return new NormalNoise(randomSource, noiseParameters.firstOctave(), noiseParameters.amplitudes(), false);
    }

    public static NormalNoise create(RandomSource randomSource, int octaves, double... amplitudes) {
        return new NormalNoise(randomSource, octaves, new DoubleArrayList(amplitudes), true);
    }

    public static NormalNoise create(RandomSource randomSource, NormalNoise.NoiseParameters noiseParameters) {
        return new NormalNoise(randomSource, noiseParameters.firstOctave(), noiseParameters.amplitudes(), true);
    }

    public static NormalNoise create(RandomSource randomSource, int octaves, DoubleList amplitudes) {
        return new NormalNoise(randomSource, octaves, amplitudes, true);
    }

    private NormalNoise(RandomSource randomSrouce, int octaves, DoubleList amplitudes, boolean bl) {
        if (bl) {
            this.first = PerlinNoise.create(randomSrouce, octaves, amplitudes);
            this.second = PerlinNoise.create(randomSrouce, octaves, amplitudes);
        } else {
            this.first = PerlinNoise.createLegacyForLegacyNormalNoise(randomSrouce, octaves, amplitudes);
            this.second = PerlinNoise.createLegacyForLegacyNormalNoise(randomSrouce, octaves, amplitudes);
        }

        int i = Integer.MAX_VALUE;
        int j = Integer.MIN_VALUE;
        DoubleListIterator doubleListIterator = amplitudes.iterator();

        while (doubleListIterator.hasNext()) {
            int k = doubleListIterator.nextIndex();
            double d = doubleListIterator.nextDouble();
            if (d != 0.0) {
                i = Math.min(i, k);
                j = Math.max(j, k);
            }
        }

        this.valueFactor = 0.16666666666666666 / expectedDeviation(j - i);
    }

    private static double expectedDeviation(int octaves) {
        return 0.1 * (1.0 + 1.0 / (octaves + 1));
    }

    public double getValue(double x, double y, double z) {
        double d = x * 1.0181268882175227;
        double e = y * 1.0181268882175227;
        double f = z * 1.0181268882175227;
        return (this.first.getValue(x, y, z) + this.second.getValue(d, e, f)) * this.valueFactor;
    }

    public NormalNoise.NoiseParameters parameters() {
        return new NormalNoise.NoiseParameters(this.first.firstOctave(), this.first.amplitudes());
    }

    @VisibleForTesting
    public void parityConfigString(StringBuilder stringBuilder) {
        stringBuilder.append("NormalNoise {");
        stringBuilder.append("first: ");
        this.first.parityConfigString(stringBuilder);
        stringBuilder.append(", second: ");
        this.second.parityConfigString(stringBuilder);
        stringBuilder.append("}");
    }

    public static class NoiseParameters {
        private final int firstOctave;
        private final DoubleList amplitudes;
        public static final Codec<NormalNoise.NoiseParameters> DIRECT_CODEC = RecordCodecBuilder.create(
            instance -> instance.group(
                    Codec.INT.fieldOf("firstOctave").forGetter(NormalNoise.NoiseParameters::firstOctave),
                    Codec.DOUBLE.listOf().fieldOf("amplitudes").forGetter(NormalNoise.NoiseParameters::amplitudes)
                )
                .apply(instance, NormalNoise.NoiseParameters::new)
        );
        public static final Codec<Supplier<NormalNoise.NoiseParameters>> CODEC = RegistryFileCodec.create(Registry.NOISE_REGISTRY, DIRECT_CODEC);

        public NoiseParameters(int i, List<Double> list) {
            this.firstOctave = i;
            this.amplitudes = new DoubleArrayList(list);
        }

        public NoiseParameters(int i, double d, double... ds) {
            this.firstOctave = i;
            this.amplitudes = new DoubleArrayList(ds);
            this.amplitudes.add(0, d);
        }

        public int firstOctave() {
            return this.firstOctave;
        }

        public DoubleList amplitudes() {
            return this.amplitudes;
        }
    }
}

