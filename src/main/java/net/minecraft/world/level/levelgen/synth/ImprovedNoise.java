package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;

public final class ImprovedNoise {
    private final byte[] p;
    public final double xo;
    public final double yo;
    public final double zo;

    public ImprovedNoise(RandomSource randomSource) {
        this.xo = randomSource.nextDouble() * 256.0;
        this.yo = randomSource.nextDouble() * 256.0;
        this.zo = randomSource.nextDouble() * 256.0;
        this.p = new byte[256];

        int j;
        for(j = 0; j < 256; ++j) {
            this.p[j] = (byte)j;
        }

        for(j = 0; j < 256; ++j) {
            int k = randomSource.nextInt(256 - j);
            byte b = this.p[j];
            this.p[j] = this.p[j + k];
            this.p[j + k] = b;
        }

    }

    public double noise(double d, double e, double f) {
        return this.noise(d, e, f, 0.0, 0.0);
    }

    @Deprecated
    public double noise(double d, double e, double f, double g, double h) {
        double i = d + this.xo;
        double j = e + this.yo;
        double k = f + this.zo;
        int l = Mth.floor(i);
        int m = Mth.floor(j);
        int n = Mth.floor(k);
        double o = i - (double)l;
        double p = j - (double)m;
        double q = k - (double)n;
        double u;
        if (g != 0.0) {
            double s;
            if (h >= 0.0 && h < p) {
                s = h;
            } else {
                s = p;
            }

            u = (double)Mth.floor(s / g + 1.0000000116860974E-7) * g;
        } else {
            u = 0.0;
        }

        return this.sampleAndLerp(l, m, n, o, p - u, q, p);
    }

    private static double gradDot(int i, double d, double e, double f) {
        return SimplexNoise.dot(SimplexNoise.GRADIENT[i & 15], d, e, f);
    }

    private int p(int i) {
        return this.p[i & 255] & 255;
    }

    private double sampleAndLerp(int i, int j, int k, double d, double e, double f, double g) {
        int l = this.p(i);
        int m = this.p(i + 1);
        int n = this.p(l + j);
        int o = this.p(l + j + 1);
        int p = this.p(m + j);
        int q = this.p(m + j + 1);
        double h = gradDot(this.p(n + k), d, e, f);
        double r = gradDot(this.p(p + k), d - 1.0, e, f);
        double s = gradDot(this.p(o + k), d, e - 1.0, f);
        double t = gradDot(this.p(q + k), d - 1.0, e - 1.0, f);
        double u = gradDot(this.p(n + k + 1), d, e, f - 1.0);
        double v = gradDot(this.p(p + k + 1), d - 1.0, e, f - 1.0);
        double w = gradDot(this.p(o + k + 1), d, e - 1.0, f - 1.0);
        double x = gradDot(this.p(q + k + 1), d - 1.0, e - 1.0, f - 1.0);
        double y = Mth.smoothstep(d);
        double z = Mth.smoothstep(g);
        double ab = Mth.smoothstep(f);
        return Mth.lerp3(y, z, ab, h, r, s, t, u, v, w, x);
    }
}

