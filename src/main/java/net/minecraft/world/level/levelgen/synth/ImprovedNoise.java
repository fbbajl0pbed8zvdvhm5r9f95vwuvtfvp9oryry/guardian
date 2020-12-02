package net.minecraft.world.level.levelgen.synth;

import java.util.Random;
import net.minecraft.util.Mth;

public final class ImprovedNoise {
    private final byte[] p;
    public final double xo;
    public final double yo;
    public final double zo;

    public ImprovedNoise(Random random) {
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;
        this.p = new byte[256];

        int j;
        for(j = 0; j < 256; ++j) {
            this.p[j] = (byte)j;
        }

        for(j = 0; j < 256; ++j) {
            int k = random.nextInt(256 - j);
            byte b = this.p[j];
            this.p[j] = this.p[j + k];
            this.p[j + k] = b;
        }

    }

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
        double r = Mth.smoothstep(o);
        double s = Mth.smoothstep(p);
        double t = Mth.smoothstep(q);
        double w;
        if (g != 0.0) {
            double u = h < 0.0 ? 0.0 : Math.min(h, p);
            w = (double)Mth.floor(u / g) * g;
        } else {
            w = 0.0;
        }

        return this.sampleAndLerp(l, m, n, o, p - w, q, r, s, t);
    }

    private static double gradDot(int i, double d, double e, double f) {
        int j = i & 15;
        return SimplexNoise.dot(SimplexNoise.GRADIENT[j], d, e, f);
    }

    private int p(int i) {
        return this.p[i & 255] & 255;
    }

    public double sampleAndLerp(int i, int j, int k, double d, double e, double f, double g, double h, double l) {
        int m = this.p(i) + j;
        int n = this.p(m) + k;
        int o = this.p(m + 1) + k;
        int p = this.p(i + 1) + j;
        int q = this.p(p) + k;
        int r = this.p(p + 1) + k;
        double s = gradDot(this.p(n), d, e, f);
        double t = gradDot(this.p(q), d - 1.0, e, f);
        double u = gradDot(this.p(o), d, e - 1.0, f);
        double v = gradDot(this.p(r), d - 1.0, e - 1.0, f);
        double w = gradDot(this.p(n + 1), d, e, f - 1.0);
        double x = gradDot(this.p(q + 1), d - 1.0, e, f - 1.0);
        double y = gradDot(this.p(o + 1), d, e - 1.0, f - 1.0);
        double z = gradDot(this.p(r + 1), d - 1.0, e - 1.0, f - 1.0);
        return Mth.lerp3(g, h, l, s, t, u, v, w, x, y, z);
    }
}

