package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.noise.SimplexNoise;

public final class C_5077341 {
    private final byte[] f_6566948;
    public final double f_7426879;
    public final double f_6671886;
    public final double f_3925128;

    public C_5077341(Random random) {
        this.f_7426879 = random.nextDouble() * 256.0;
        this.f_6671886 = random.nextDouble() * 256.0;
        this.f_3925128 = random.nextDouble() * 256.0;
        this.f_6566948 = new byte[256];

        for (int i = 0; i < 256; i++) {
            this.f_6566948[i] = (byte)i;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
            byte b = this.f_6566948[j];
            this.f_6566948[j] = this.f_6566948[j + k];
            this.f_6566948[j + k] = b;
        }
    }

    public double m_1370863(double d, double e, double f, double g, double h) {
        double i = d + this.f_7426879;
        double j = e + this.f_6671886;
        double k = f + this.f_3925128;
        int l = MathHelper.floor(i);
        int m = MathHelper.floor(j);
        int n = MathHelper.floor(k);
        double o = i - l;
        double p = j - m;
        double q = k - n;
        double r = MathHelper.m_5700508(o);
        double s = MathHelper.m_5700508(p);
        double t = MathHelper.m_5700508(q);
        double v;
        if (g != 0.0) {
            double u = Math.min(h, p);
            v = MathHelper.floor(u / g) * g;
        } else {
            v = 0.0;
        }

        return this.m_9734715(l, m, n, o, p - v, q, r, s, t);
    }

    private static double m_7444832(int i, double d, double e, double f) {
        int j = i & 15;
        return SimplexNoise.dot(SimplexNoise.GRADIENTS[j], d, e, f);
    }

    private int m_6945318(int i) {
        return this.f_6566948[i & 0xFF] & 0xFF;
    }

    public double m_9734715(int i, int j, int k, double d, double e, double f, double g, double h, double l) {
        int m = this.m_6945318(i) + j;
        int n = this.m_6945318(m) + k;
        int o = this.m_6945318(m + 1) + k;
        int p = this.m_6945318(i + 1) + j;
        int q = this.m_6945318(p) + k;
        int r = this.m_6945318(p + 1) + k;
        double s = m_7444832(this.m_6945318(n), d, e, f);
        double t = m_7444832(this.m_6945318(q), d - 1.0, e, f);
        double u = m_7444832(this.m_6945318(o), d, e - 1.0, f);
        double v = m_7444832(this.m_6945318(r), d - 1.0, e - 1.0, f);
        double w = m_7444832(this.m_6945318(n + 1), d, e, f - 1.0);
        double x = m_7444832(this.m_6945318(q + 1), d - 1.0, e, f - 1.0);
        double y = m_7444832(this.m_6945318(o + 1), d, e - 1.0, f - 1.0);
        double z = m_7444832(this.m_6945318(r + 1), d - 1.0, e - 1.0, f - 1.0);
        return MathHelper.m_7304439(g, h, l, s, t, u, v, w, x, y, z);
    }
}

