package net.minecraft.world.level.levelgen;

import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.synth.NoiseUtils;
import net.minecraft.world.level.levelgen.synth.NormalNoise;

public class NoodleCavifier {
    private static final int NOODLES_MAX_Y = 30;
    private static final double SPACING_AND_STRAIGHTNESS = 1.5;
    private static final double XZ_FREQUENCY = 2.6666666666666665;
    private static final double Y_FREQUENCY = 2.6666666666666665;
    private final NormalNoise toggleNoiseSource;
    private final NormalNoise thicknessNoiseSource;
    private final NormalNoise noodleANoiseSource;
    private final NormalNoise noodleBNoiseSource;

    public NoodleCavifier(long seed) {
        Random random = new Random(seed);
        this.toggleNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.thicknessNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -8, 1.0);
        this.noodleANoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
        this.noodleBNoiseSource = NormalNoise.create(new SimpleRandomSource(random.nextLong()), -7, 1.0);
    }

    public void fillToggleNoiseColumn(double[] ds, int i, int j, int k, int l) {
        this.fillNoiseColumn(ds, i, j, k, l, this.toggleNoiseSource, 1.0);
    }

    public void fillThicknessNoiseColumn(double[] ds, int i, int j, int k, int l) {
        this.fillNoiseColumn(ds, i, j, k, l, this.thicknessNoiseSource, 1.0);
    }

    public void fillRidgeANoiseColumn(double[] ds, int i, int j, int k, int l) {
        this.fillNoiseColumn(ds, i, j, k, l, this.noodleANoiseSource, 2.6666666666666665, 2.6666666666666665);
    }

    public void fillRidgeBNoiseColumn(double[] ds, int i, int j, int k, int l) {
        this.fillNoiseColumn(ds, i, j, k, l, this.noodleBNoiseSource, 2.6666666666666665, 2.6666666666666665);
    }

    public void fillNoiseColumn(double[] ds, int i, int j, int k, int l, NormalNoise normalNoise, double d) {
        this.fillNoiseColumn(ds, i, j, k, l, normalNoise, d, d);
    }

    public void fillNoiseColumn(double[] ds, int i, int j, int k, int l, NormalNoise normalNoise, double d, double e) {
        int m = 8;
        int n = 4;

        for (int o = 0; o < l; o++) {
            int p = o + k;
            int q = i * 4;
            int r = p * 8;
            int s = j * 4;
            double f;
            if (r < 38) {
                f = NoiseUtils.sampleNoiseAndMapToRange(normalNoise, q * d, r * e, s * d, -1.0, 1.0);
            } else {
                f = 1.0;
            }

            ds[o] = f;
        }
    }

    public double noodleCavify(double d, int i, int j, int k, double e, double f, double g, double h, int minY) {
        if (j > 30 || j < minY + 4) {
            return d;
        }

        if (d < 0.0) {
            return d;
        }

        if (e < 0.0) {
            return d;
        }

        double l = 0.05;
        double m = 0.1;
        double n = Mth.clampedMap(f, -1.0, 1.0, 0.05, 0.1);
        double o = Math.abs(1.5 * g) - n;
        double p = Math.abs(1.5 * h) - n;
        double q = Math.max(o, p);
        return Math.min(d, q);
    }
}

