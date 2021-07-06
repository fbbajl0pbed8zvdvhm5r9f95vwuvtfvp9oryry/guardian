package net.minecraft.world.level.levelgen.synth;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.List;
import java.util.function.LongFunction;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;
import net.minecraft.world.level.levelgen.WorldgenRandom;

/**
 * This class generates multiple octaves of perlin noise. Each individual octave is an instance of {@link net.minecraft.world.level.levelgen.synth.ImprovedNoise}.
 * Mojang uses the term 'Perlin' to describe octaves or fBm (Fractal Brownian Motion) noise.
 */
public class PerlinNoise implements SurfaceNoise {
    private static final int ROUND_OFF = 33554432;
    private final ImprovedNoise[] noiseLevels;
    private final DoubleList amplitudes;
    private final double lowestFreqValueFactor;
    private final double lowestFreqInputFactor;

    public PerlinNoise(RandomSource randomSource, IntStream octaves) {
        this(randomSource, octaves.boxed().collect(ImmutableList.toImmutableList()));
    }

    public PerlinNoise(RandomSource randomSource, List<Integer> octaves) {
        this(randomSource, new IntRBTreeSet(octaves));
    }

    public static PerlinNoise create(RandomSource randomSource, int octaves, double... amplitudes) {
        return create(randomSource, octaves, new DoubleArrayList(amplitudes));
    }

    public static PerlinNoise create(RandomSource randomSource, int octaves, DoubleList amplitudes) {
        return new PerlinNoise(randomSource, Pair.of(octaves, amplitudes));
    }

    private static Pair<Integer, DoubleList> makeAmplitudes(IntSortedSet octaves) {
        if (octaves.isEmpty()) {
            throw new IllegalArgumentException("Need some octaves!");
        }

        int i = -octaves.firstInt();
        int j = octaves.lastInt();
        int k = i + j + 1;
        if (k < 1) {
            throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
        }

        DoubleList doubleList = new DoubleArrayList(new double[k]);
        IntBidirectionalIterator intBidirectionalIterator = octaves.iterator();

        while (intBidirectionalIterator.hasNext()) {
            int l = intBidirectionalIterator.nextInt();
            doubleList.set(l + i, 1.0);
        }

        return Pair.of(-i, doubleList);
    }

    private PerlinNoise(RandomSource randomSource, IntSortedSet octaves) {
        this(randomSource, octaves, WorldgenRandom::new);
    }

    private PerlinNoise(RandomSource randomSource, IntSortedSet octaves, LongFunction<RandomSource> randomSourceFactory) {
        this(randomSource, makeAmplitudes(octaves), randomSourceFactory);
    }

    protected PerlinNoise(RandomSource randomSource, Pair<Integer, DoubleList> amplitudes) {
        this(randomSource, amplitudes, WorldgenRandom::new);
    }

    protected PerlinNoise(RandomSource randomSource, Pair<Integer, DoubleList> amplitudes, LongFunction<RandomSource> randomSourceFactory) {
        int i = amplitudes.getFirst();
        this.amplitudes = amplitudes.getSecond();
        ImprovedNoise improvedNoise = new ImprovedNoise(randomSource);
        int j = this.amplitudes.size();
        int k = -i;
        this.noiseLevels = new ImprovedNoise[j];
        if (k >= 0 && k < j) {
            double d = this.amplitudes.getDouble(k);
            if (d != 0.0) {
                this.noiseLevels[k] = improvedNoise;
            }
        }

        for (int l = k - 1; l >= 0; l--) {
            if (l < j) {
                double e = this.amplitudes.getDouble(l);
                if (e != 0.0) {
                    this.noiseLevels[l] = new ImprovedNoise(randomSource);
                } else {
                    skipOctave(randomSource);
                }
            } else {
                skipOctave(randomSource);
            }
        }

        if (k < j - 1) {
            throw new IllegalArgumentException("Positive octaves are temporarily disabled");
        }

        this.lowestFreqInputFactor = Math.pow(2.0, -k);
        this.lowestFreqValueFactor = Math.pow(2.0, j - 1) / (Math.pow(2.0, j) - 1.0);
    }

    private static void skipOctave(RandomSource randomSource) {
        randomSource.consumeCount(262);
    }

    public double getValue(double x, double y, double z) {
        return this.getValue(x, y, z, 0.0, 0.0, false);
    }

    @Deprecated
    public double getValue(double x, double y, double z, double yScale, double yMax, boolean useFixedY) {
        double d = 0.0;
        double e = this.lowestFreqInputFactor;
        double f = this.lowestFreqValueFactor;

        for (int i = 0; i < this.noiseLevels.length; i++) {
            ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise != null) {
                double g = improvedNoise.noise(wrap(x * e), useFixedY ? -improvedNoise.yo : wrap(y * e), wrap(z * e), yScale * e, yMax * e);
                d += this.amplitudes.getDouble(i) * g * f;
            }

            e *= 2.0;
            f /= 2.0;
        }

        return d;
    }

    /**
     * @return A single octave of Perlin noise.
     */
    @Nullable
    public ImprovedNoise getOctaveNoise(int octave) {
        return this.noiseLevels[this.noiseLevels.length - 1 - octave];
    }

    public static double wrap(double value) {
        return value - Mth.lfloor(value / 3.3554432E7 + 0.5) * 3.3554432E7;
    }

    @Override
    public double getSurfaceNoiseValue(double x, double y, double z, double yMax) {
        return this.getValue(x, y, 0.0, z, yMax, false);
    }
}

