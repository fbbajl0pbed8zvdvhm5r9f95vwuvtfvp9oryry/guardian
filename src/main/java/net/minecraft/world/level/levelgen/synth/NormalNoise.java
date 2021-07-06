package net.minecraft.world.level.levelgen.synth;

import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.doubles.DoubleListIterator;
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

    public static NormalNoise create(RandomSource randomSource, int octaves, double... amplitudes) {
        return new NormalNoise(randomSource, octaves, new DoubleArrayList(amplitudes));
    }

    public static NormalNoise create(RandomSource randomSource, int octaves, DoubleList amplitudes) {
        return new NormalNoise(randomSource, octaves, amplitudes);
    }

    private NormalNoise(RandomSource randomSource, int octaves, DoubleList amplitudes) {
        this.first = PerlinNoise.create(randomSource, octaves, amplitudes);
        this.second = PerlinNoise.create(randomSource, octaves, amplitudes);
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
}

