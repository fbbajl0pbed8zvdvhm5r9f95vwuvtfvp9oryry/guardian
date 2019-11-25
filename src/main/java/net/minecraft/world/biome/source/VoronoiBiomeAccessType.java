package net.minecraft.world.biome.source;

import net.minecraft.world.biome.Biome;

public enum VoronoiBiomeAccessType implements BiomeAccessType {
    INSTANCE;

    @Override
    public Biome getBiome(long seed, int x, int y, int z, BiomeAccess.Storage storage) {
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
            double g = bl ? d : 1.0 - d;
            double h = bl2 ? e : 1.0 - e;
            double s = bl3 ? f : 1.0 - f;
            ds[o] = calcChance(seed, p, q, r, g, h, s);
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
        return storage.getBiomeForNoiseGen(w, ab, bb);
    }

    private static double calcChance(long seed, int x, int y, int z, double xFraction, double yFraction, double zFraction) {
        long l = seed;
        l = SeedMixer.mixSeed(l, x);
        l = SeedMixer.mixSeed(l, y);
        l = SeedMixer.mixSeed(l, z);
        l = SeedMixer.mixSeed(l, x);
        l = SeedMixer.mixSeed(l, y);
        l = SeedMixer.mixSeed(l, z);
        double d = distribute(l);
        l = SeedMixer.mixSeed(l, seed);
        double e = distribute(l);
        l = SeedMixer.mixSeed(l, seed);
        double f = distribute(l);
        return sqr(zFraction + f) + sqr(yFraction + e) + sqr(xFraction + d);
    }

    private static double distribute(long seed) {
        double d = (int)Math.floorMod(seed >> 24, 1024L) / 1024.0;
        return (d - 0.5) * 0.9;
    }

    private static double sqr(double d) {
        return d * d;
    }
}

