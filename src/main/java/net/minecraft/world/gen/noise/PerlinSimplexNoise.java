package net.minecraft.world.gen.noise;

import java.util.Random;

public class PerlinSimplexNoise extends Noise {
    private final SimplexNoise[] noiseLevels;
    private final int levels;

    public PerlinSimplexNoise(Random random, int i) {
        this.levels = i;
        this.noiseLevels = new SimplexNoise[i];

        for (int j = 0; j < i; j++) {
            this.noiseLevels[j] = new SimplexNoise(random);
        }
    }

    public double getValue(double d, double e) {
        double f = 0.0;
        double g = 1.0;

        for (int i = 0; i < this.levels; i++) {
            f += this.noiseLevels[i].getValue(d * g, e * g) / g;
            g /= 2.0;
        }

        return f;
    }

    public double[] getRegion(double[] ds, double d, double e, int i, int j, double f, double g, double h) {
        return this.getRegion(ds, d, e, i, j, f, g, h, 0.5);
    }

    public double[] getRegion(double[] ds, double d, double e, int i, int j, double f, double g, double h, double k) {
        if (ds != null && ds.length >= i * j) {
            for (int l = 0; l < ds.length; l++) {
                ds[l] = 0.0;
            }
        } else {
            ds = new double[i * j];
        }

        double m = 1.0;
        double n = 1.0;

        for (int o = 0; o < this.levels; o++) {
            this.noiseLevels[o].add(ds, d, e, i, j, f * n * m, g * n * m, 0.55 / m);
            n *= h;
            m *= k;
        }

        return ds;
    }
}

