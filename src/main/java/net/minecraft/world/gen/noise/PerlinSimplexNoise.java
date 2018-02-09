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

    public double[] getRegion(double d, double e, int i, int j, double f, double g, double h) {
        return this.getRegion(d, e, i, j, f, g, h, 0.5);
    }

    public double[] getRegion(double d, double e, int i, int j, double f, double g, double h, double k) {
        double[] ds = new double[i * j];
        double l = 1.0;
        double m = 1.0;

        for (int n = 0; n < this.levels; n++) {
            this.noiseLevels[n].add(ds, d, e, i, j, f * m * l, g * m * l, 0.55 / l);
            m *= h;
            l *= k;
        }

        return ds;
    }
}

