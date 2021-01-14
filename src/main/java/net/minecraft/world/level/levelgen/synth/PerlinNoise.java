package net.minecraft.world.level.levelgen.synth;

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.doubles.DoubleArrayList;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.ints.IntBidirectionalIterator;
import it.unimi.dsi.fastutil.ints.IntRBTreeSet;
import it.unimi.dsi.fastutil.ints.IntSortedSet;
import java.util.List;
import java.util.stream.IntStream;
import javax.annotation.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.WorldgenRandom;

public class PerlinNoise implements SurfaceNoise {
    private final ImprovedNoise[] noiseLevels;
    private final DoubleList amplitudes;
    private final double lowestFreqValueFactor;
    private final double lowestFreqInputFactor;

    public PerlinNoise(WorldgenRandom worldgenRandom, IntStream intStream) {
        this(worldgenRandom, intStream.boxed().collect(ImmutableList.toImmutableList()));
    }

    public PerlinNoise(WorldgenRandom worldgenRandom, List<Integer> list) {
        this(worldgenRandom, new IntRBTreeSet(list));
    }

    public static PerlinNoise create(WorldgenRandom worldgenRandom, int i, DoubleList doubleList) {
        return new PerlinNoise(worldgenRandom, Pair.of(i, doubleList));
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

    private PerlinNoise(WorldgenRandom worldgenRandom, IntSortedSet intSortedSet) {
        this(worldgenRandom, makeAmplitudes(intSortedSet));
    }

    private PerlinNoise(WorldgenRandom worldgenRandom, Pair<Integer, DoubleList> pair) {
        int i = pair.getFirst();
        this.amplitudes = pair.getSecond();
        ImprovedNoise improvedNoise = new ImprovedNoise(worldgenRandom);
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
                    this.noiseLevels[l] = new ImprovedNoise(worldgenRandom);
                } else {
                    worldgenRandom.consumeCount(262);
                }
            } else {
                worldgenRandom.consumeCount(262);
            }
        }

        if (k < j - 1) {
            long m = (long)(improvedNoise.noise(0.0, 0.0, 0.0, 0.0, 0.0) * 9.223372E18F);
            WorldgenRandom worldgenRandom2 = new WorldgenRandom(m);

            for (int n = k + 1; n < j; n++) {
                if (n >= 0) {
                    double f = this.amplitudes.getDouble(n);
                    if (f != 0.0) {
                        this.noiseLevels[n] = new ImprovedNoise(worldgenRandom2);
                    } else {
                        worldgenRandom2.consumeCount(262);
                    }
                } else {
                    worldgenRandom2.consumeCount(262);
                }
            }
        }

        this.lowestFreqInputFactor = Math.pow(2.0, -k);
        this.lowestFreqValueFactor = Math.pow(2.0, j - 1) / (Math.pow(2.0, j) - 1.0);
    }

    public double getValue(double x, double y, double z) {
        return this.getValue(x, y, z, 0.0, 0.0, false);
    }

    public double getValue(double x, double y, double z, double d, double e, boolean bl) {
        double f = 0.0;
        double g = this.lowestFreqInputFactor;
        double h = this.lowestFreqValueFactor;

        for (int i = 0; i < this.noiseLevels.length; i++) {
            ImprovedNoise improvedNoise = this.noiseLevels[i];
            if (improvedNoise != null) {
                f += this.amplitudes.getDouble(i) * improvedNoise.noise(wrap(x * g), bl ? -improvedNoise.yo : wrap(y * g), wrap(z * g), d * g, e * g) * h;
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

