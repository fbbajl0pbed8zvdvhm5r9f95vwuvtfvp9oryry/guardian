package net.minecraft.world.level.biome;

import net.minecraft.util.LinearCongruentialGenerator;

public enum FuzzyOffsetBiomeZoomer implements BiomeZoomer {
    INSTANCE;

    public Biome getBiome(long l, int i, int j, int k, BiomeManager.NoiseBiomeSource noiseBiomeSource) {
        int m = i - 2;
        int n = j - 2;
        int o = k - 2;
        int p = m >> 2;
        int q = n >> 2;
        int r = o >> 2;
        double d = (double)(m & 3) / 4.0;
        double e = (double)(n & 3) / 4.0;
        double f = (double)(o & 3) / 4.0;
        double[] ds = new double[8];

        int x;
        int bb;
        int cb;
        for(x = 0; x < 8; ++x) {
            boolean bl = (x & 4) == 0;
            boolean bl2 = (x & 2) == 0;
            boolean bl3 = (x & 1) == 0;
            bb = bl ? p : p + 1;
            cb = bl2 ? q : q + 1;
            int v = bl3 ? r : r + 1;
            double g = bl ? d : d - 1.0;
            double h = bl2 ? e : e - 1.0;
            double w = bl3 ? f : f - 1.0;
            ds[x] = getFiddledDistance(l, bb, cb, v, g, h, w);
        }

        x = 0;
        double y = ds[0];

        int z;
        for(z = 1; z < 8; ++z) {
            if (y > ds[z]) {
                x = z;
                y = ds[z];
            }
        }

        z = (x & 4) == 0 ? p : p + 1;
        bb = (x & 2) == 0 ? q : q + 1;
        cb = (x & 1) == 0 ? r : r + 1;
        return noiseBiomeSource.getNoiseBiome(z, bb, cb);
    }

    private static double getFiddledDistance(long l, int i, int j, int k, double d, double e, double f) {
        long m = LinearCongruentialGenerator.next(l, (long)i);
        m = LinearCongruentialGenerator.next(m, (long)j);
        m = LinearCongruentialGenerator.next(m, (long)k);
        m = LinearCongruentialGenerator.next(m, (long)i);
        m = LinearCongruentialGenerator.next(m, (long)j);
        m = LinearCongruentialGenerator.next(m, (long)k);
        double g = getFiddle(m);
        m = LinearCongruentialGenerator.next(m, l);
        double h = getFiddle(m);
        m = LinearCongruentialGenerator.next(m, l);
        double n = getFiddle(m);
        return sqr(f + n) + sqr(e + h) + sqr(d + g);
    }

    private static double getFiddle(long l) {
        double d = (double)((int)Math.floorMod(l >> 24, 1024L)) / 1024.0;
        return (d - 0.5) * 0.9;
    }

    private static double sqr(double d) {
        return d * d;
    }
}

