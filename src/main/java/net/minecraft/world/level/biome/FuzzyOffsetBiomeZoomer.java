package net.minecraft.world.level.biome;

import net.minecraft.util.LinearCongruentialGenerator;

public enum FuzzyOffsetBiomeZoomer implements BiomeZoomer {
    INSTANCE;

    private static final int ZOOM_BITS = 2;
    private static final int ZOOM = 4;
    private static final int ZOOM_MASK = 3;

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
        int o = 0;
        double g = Double.POSITIVE_INFINITY;

        for (int p = 0; p < 8; p++) {
            boolean bl = (p & 4) == 0;
            boolean bl2 = (p & 2) == 0;
            boolean bl3 = (p & 1) == 0;
            int q = bl ? l : l + 1;
            int r = bl2 ? m : m + 1;
            int s = bl3 ? n : n + 1;
            double h = bl ? d : d - 1.0;
            double t = bl2 ? e : e - 1.0;
            double u = bl3 ? f : f - 1.0;
            double v = getFiddledDistance(seed, q, r, s, h, t, u);
            if (g > v) {
                o = p;
                g = v;
            }
        }

        int w = (o & 4) == 0 ? l : l + 1;
        int ab = (o & 2) == 0 ? m : m + 1;
        int bb = (o & 1) == 0 ? n : n + 1;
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
        double d = Math.floorMod(seed >> 24, 1024) / 1024.0;
        return (d - 0.5) * 0.9;
    }

    private static double sqr(double x) {
        return x * x;
    }
}

