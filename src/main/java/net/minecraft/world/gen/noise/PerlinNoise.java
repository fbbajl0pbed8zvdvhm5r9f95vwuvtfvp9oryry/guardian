package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.util.math.MathHelper;

public class PerlinNoise extends Noise {
    private final ImprovedNoise[] noiseLevels;
    private final int levels;

    public PerlinNoise(Random random, int i) {
        this.levels = i;
        this.noiseLevels = new ImprovedNoise[i];

        for (int j = 0; j < i; j++) {
            this.noiseLevels[j] = new ImprovedNoise(random);
        }
    }

    public double noise(double d, double e, double f) {
        double g = 0.0;
        double h = 1.0;

        for (int i = 0; i < this.levels; i++) {
            g += this.noiseLevels[i].noise(d * h, e * h, f * h) / h;
            h /= 2.0;
        }

        return g;
    }

    public double[] getRegion(int i, int j, int k, int l, int m, int n, double d, double e, double f) {
        double[] ds = new double[l * m * n];
        double g = 1.0;

        for (int o = 0; o < this.levels; o++) {
            double h = i * g * d;
            double p = j * g * e;
            double q = k * g * f;
            long r = MathHelper.lfloor(h);
            long s = MathHelper.lfloor(q);
            h -= r;
            q -= s;
            r %= 16777216L;
            s %= 16777216L;
            h += r;
            q += s;
            this.noiseLevels[o].add(ds, h, p, q, l, m, n, d * g, e * g, f * g, g);
            g /= 2.0;
        }

        return ds;
    }

    public double[] getRegion(int i, int j, int k, int l, double d, double e, double f) {
        return this.getRegion(i, 10, j, k, 1, l, d, 1.0, e);
    }
}

