package net.minecraft.util.math.noise;

import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.WorldGenRandom;

public final class PerlinNoiseSampler {
    private static final float field_31701 = 1.0E-7F;
    private final byte[] permutations;
    public final double originX;
    public final double originY;
    public final double originZ;

    public PerlinNoiseSampler(WorldGenRandom random) {
        this.originX = random.nextDouble() * 256.0;
        this.originY = random.nextDouble() * 256.0;
        this.originZ = random.nextDouble() * 256.0;
        this.permutations = new byte[256];

        for (int i = 0; i < 256; i++) {
            this.permutations[i] = (byte)i;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
            byte b = this.permutations[j];
            this.permutations[j] = this.permutations[j + k];
            this.permutations[j + k] = b;
        }
    }

    public double sample(double x, double y, double z) {
        return this.sample(x, y, z, 0.0, 0.0);
    }

    @Deprecated
    public double sample(double x, double y, double z, double yScale, double yMax) {
        double d = x + this.originX;
        double e = y + this.originY;
        double f = z + this.originZ;
        int i = MathHelper.floor(d);
        int j = MathHelper.floor(e);
        int k = MathHelper.floor(f);
        double g = d - i;
        double h = e - j;
        double l = f - k;
        double o;
        if (yScale != 0.0) {
            double m;
            if (yMax >= 0.0 && yMax < h) {
                m = yMax;
            } else {
                m = h;
            }

            o = MathHelper.floor(m / yScale + 1.0E-7F) * yScale;
        } else {
            o = 0.0;
        }

        return this.sample(i, j, k, g, h - o, l, h);
    }

    public double method_35477(double d, double e, double f, double[] ds) {
        double g = d + this.originX;
        double h = e + this.originY;
        double i = f + this.originZ;
        int j = MathHelper.floor(g);
        int k = MathHelper.floor(h);
        int l = MathHelper.floor(i);
        double m = g - j;
        double n = h - k;
        double o = i - l;
        return this.method_35478(j, k, l, m, n, o, ds);
    }

    private static double grad(int hash, double x, double y, double z) {
        return SimplexNoiseSampler.dot(SimplexNoiseSampler.GRADIENTS[hash & 15], x, y, z);
    }

    private int getGradient(int hash) {
        return this.permutations[hash & 0xFF] & 0xFF;
    }

    private double sample(int sectionX, int sectionY, int sectionZ, double localX, double localY, double localZ, double fadeLocalX) {
        int i = this.getGradient(sectionX);
        int j = this.getGradient(sectionX + 1);
        int k = this.getGradient(i + sectionY);
        int l = this.getGradient(i + sectionY + 1);
        int m = this.getGradient(j + sectionY);
        int n = this.getGradient(j + sectionY + 1);
        double d = grad(this.getGradient(k + sectionZ), localX, localY, localZ);
        double e = grad(this.getGradient(m + sectionZ), localX - 1.0, localY, localZ);
        double f = grad(this.getGradient(l + sectionZ), localX, localY - 1.0, localZ);
        double g = grad(this.getGradient(n + sectionZ), localX - 1.0, localY - 1.0, localZ);
        double h = grad(this.getGradient(k + sectionZ + 1), localX, localY, localZ - 1.0);
        double o = grad(this.getGradient(m + sectionZ + 1), localX - 1.0, localY, localZ - 1.0);
        double p = grad(this.getGradient(l + sectionZ + 1), localX, localY - 1.0, localZ - 1.0);
        double q = grad(this.getGradient(n + sectionZ + 1), localX - 1.0, localY - 1.0, localZ - 1.0);
        double r = MathHelper.perlinFade(localX);
        double s = MathHelper.perlinFade(fadeLocalX);
        double t = MathHelper.perlinFade(localZ);
        return MathHelper.lerp3(r, s, t, d, e, f, g, h, o, p, q);
    }

    private double method_35478(int i, int j, int k, double d, double e, double f, double[] ds) {
        int l = this.getGradient(i);
        int m = this.getGradient(i + 1);
        int n = this.getGradient(l + j);
        int o = this.getGradient(l + j + 1);
        int p = this.getGradient(m + j);
        int q = this.getGradient(m + j + 1);
        int r = this.getGradient(n + k);
        int s = this.getGradient(p + k);
        int t = this.getGradient(o + k);
        int u = this.getGradient(q + k);
        int v = this.getGradient(n + k + 1);
        int w = this.getGradient(p + k + 1);
        int x = this.getGradient(o + k + 1);
        int y = this.getGradient(q + k + 1);
        int[] is = SimplexNoiseSampler.GRADIENTS[r & 15];
        int[] js = SimplexNoiseSampler.GRADIENTS[s & 15];
        int[] ks = SimplexNoiseSampler.GRADIENTS[t & 15];
        int[] ls = SimplexNoiseSampler.GRADIENTS[u & 15];
        int[] ms = SimplexNoiseSampler.GRADIENTS[v & 15];
        int[] ns = SimplexNoiseSampler.GRADIENTS[w & 15];
        int[] os = SimplexNoiseSampler.GRADIENTS[x & 15];
        int[] ps = SimplexNoiseSampler.GRADIENTS[y & 15];
        double g = SimplexNoiseSampler.dot(is, d, e, f);
        double h = SimplexNoiseSampler.dot(js, d - 1.0, e, f);
        double z = SimplexNoiseSampler.dot(ks, d, e - 1.0, f);
        double ab = SimplexNoiseSampler.dot(ls, d - 1.0, e - 1.0, f);
        double bb = SimplexNoiseSampler.dot(ms, d, e, f - 1.0);
        double cb = SimplexNoiseSampler.dot(ns, d - 1.0, e, f - 1.0);
        double db = SimplexNoiseSampler.dot(os, d, e - 1.0, f - 1.0);
        double eb = SimplexNoiseSampler.dot(ps, d - 1.0, e - 1.0, f - 1.0);
        double fb = MathHelper.perlinFade(d);
        double gb = MathHelper.perlinFade(e);
        double hb = MathHelper.perlinFade(f);
        double ib = MathHelper.lerp3(fb, gb, hb, is[0], js[0], ks[0], ls[0], ms[0], ns[0], os[0], ps[0]);
        double jb = MathHelper.lerp3(fb, gb, hb, is[1], js[1], ks[1], ls[1], ms[1], ns[1], os[1], ps[1]);
        double kb = MathHelper.lerp3(fb, gb, hb, is[2], js[2], ks[2], ls[2], ms[2], ns[2], os[2], ps[2]);
        double lb = MathHelper.lerp2(gb, hb, h - g, ab - z, cb - bb, eb - db);
        double mb = MathHelper.lerp2(hb, fb, z - g, db - bb, ab - h, eb - cb);
        double nb = MathHelper.lerp2(fb, gb, bb - g, cb - h, db - z, eb - ab);
        double ob = MathHelper.method_34956(d);
        double pb = MathHelper.method_34956(e);
        double qb = MathHelper.method_34956(f);
        double rb = ib + ob * lb;
        double sb = jb + pb * mb;
        double tb = kb + qb * nb;
        ds[0] += rb;
        ds[1] += sb;
        ds[2] += tb;
        return MathHelper.lerp3(fb, gb, hb, g, h, z, ab, bb, cb, db, eb);
    }
}

