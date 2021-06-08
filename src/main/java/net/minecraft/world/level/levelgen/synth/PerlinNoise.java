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

public class PerlinNoise implements SurfaceNoise {
    private static final int ROUND_OFF = 33554432;
    private final ImprovedNoise[] noiseLevels;
    private final DoubleList amplitudes;
    private final double lowestFreqValueFactor;
    private final double lowestFreqInputFactor;

    public PerlinNoise(RandomSource randomSource, IntStream intStream) {
        this(randomSource, intStream.boxed().collect(ImmutableList.toImmutableList()));
    }

    public PerlinNoise(RandomSource randomSource, List<Integer> list) {
        this(randomSource, new IntRBTreeSet(list));
    }

    public static PerlinNoise create(RandomSource randomSource, int i, double... amplitudes) {
        return create(randomSource, i, new DoubleArrayList(amplitudes));
    }

    public static PerlinNoise create(RandomSource randomSource, int i, DoubleList amplitudes) {
        return new PerlinNoise(randomSource, Pair.of(i, amplitudes));
    }

    private static Pair<Integer, DoubleList> makeAmplitudes(IntSortedSet intSortedSet) {
        if (intSortedSet.isEmpty()) {
            throw new IllegalArgumentException("Need some octaves!");
        }

        int i = -intSortedSet.firstInt();
        int j = intSortedSet.lastInt();
        int k = i + j + 1;
        if (k < 1) {
            throw new IllegalArgumentException("Total number of octaves needs to be >= 1");
        }

        DoubleList doubleList = new DoubleArrayList(new double[k]);
        IntBidirectionalIterator intBidirectionalIterator = intSortedSet.iterator();

        while (intBidirectionalIterator.hasNext()) {
            int l = intBidirectionalIterator.nextInt();
            doubleList.set(l + i, 1.0);
        }

        return Pair.of(-i, doubleList);
    }

    private PerlinNoise(RandomSource randomSource, IntSortedSet intSortedSet) {
        this(randomSource, intSortedSet, WorldgenRandom::new);
    }

    private PerlinNoise(RandomSource randomSource, IntSortedSet intSortedSet, LongFunction<RandomSource> longFunction) {
        this(randomSource, makeAmplitudes(intSortedSet), longFunction);
    }

    protected PerlinNoise(RandomSource randomSource, Pair<Integer, DoubleList> pair) {
        this(randomSource, pair, WorldgenRandom::new);
    }

    protected PerlinNoise(RandomSource randomSource, Pair<Integer, DoubleList> pair, LongFunction<RandomSource> longFunction) {
        int i = pair.getFirst();
        this.amplitudes = pair.getSecond();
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
    public double getValue(double x, double y, double z, double d, double e, boolean bl) {
        double f = 0.0;
        double g = this.lowestFreqInputFactor;
        double h = this.lowestFreqValueFactor;

        for (int i = 0; i < this.noiseLevels.length; i++) {
            ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise != null) {
                double j = improvedNoise.noise(wrap(x * g), bl ? -improvedNoise.yo : wrap(y * g), wrap(z * g), d * g, e * g);
                f += this.amplitudes.getDouble(i) * j * h;
            }

            g *= 2.0;
            h /= 2.0;
        }

        return f;
    }

    @Nullable
    public ImprovedNoise getOctaveNoise(int octaveIndex) {
        return this.noiseLevels[this.noiseLevels.length - 1 - octaveIndex];
    }

    public static double wrap(double d) {
        return d - Mth.lfloor(d / 3.3554432E7 + 0.5) * 3.3554432E7;
    }

    @Override
    public double getSurfaceNoiseValue(double x, double y, double z, double d) {
        return this.getValue(x, y, 0.0, z, d, false);
    }
}

