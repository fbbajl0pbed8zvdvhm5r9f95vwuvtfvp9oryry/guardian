package net.minecraft.world.level.biome;

import net.minecraft.util.LinearCongruentialGenerator;

public enum FuzzyOffsetBiomeZoomer implements BiomeZoomer {
    INSTANCE;

    @Override
    public Biome getBiome(long seed, int x, int y, int z, BiomeManager.NoiseBiomeSource biomeReader) {
        int i = x - 2;
        int j = y - 2;
        int k = z - 2;
        int l = i >> 2;
        int m = j >> 2;
        int n = k >> 2;
        double d = (i & 3) / 4.0;
        double e = (j & 3) / 4.0;
        double f = (k & 3) / 4.0;
        double[] ds = new double[8];

        for (int o = 0; o < 8; o++) {
            boolean bl = (o & 4) == 0;
            boolean bl2 = (o & 2) == 0;
            boolean bl3 = (o & 1) == 0;
            int p = bl ? l : l + 1;
            int q = bl2 ? m : m + 1;
            int r = bl3 ? n : n + 1;
            double g = bl ? d : d - 1.0;
            double h = bl2 ? e : e - 1.0;
            double s = bl3 ? f : f - 1.0;
            ds[o] = getFiddledDistance(seed, p, q, r, g, h, s);
        }

        int t = 0;
        double u = ds[0];

        for (int v = 1; v < 8; v++) {
            if (u > ds[v]) {
                t = v;
                u = ds[v];
            }
        }

        int w = (t & 4) == 0 ? l : l + 1;
        int ab = (t & 2) == 0 ? m : m + 1;
        int bb = (t & 1) == 0 ? n : n + 1;
        return biomeReader.getNoiseBiome(w, ab, bb);
    }

    private static double getFiddledDistance(long seed, int x, int y, int z, double scaleX, double scaleY, double scaleZ) {
        long l = seed;
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        l = LinearCongruentialGenerator.next(l, x);
        l = LinearCongruentialGenerator.next(l, y);
        l = LinearCongruentialGenerator.next(l, z);
        double d = getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        double e = getFiddle(l);
        l = LinearCongruentialGenerator.next(l, seed);
        double f = getFiddle(l);
        return sqr(scaleZ + f) + sqr(scaleY + e) + sqr(scaleX + d);
    }

    private static double getFiddle(long seed) {
        double d = (int)Math.floorMod(seed >> 24, 1024L) / 1024.0;
        return (d - 0.5) * 0.9;
    }

    private static double sqr(double x) {
        return x * x;
    }
}

