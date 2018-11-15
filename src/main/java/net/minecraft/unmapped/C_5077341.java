package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.noise.SimplexNoise;

public class C_5077341 {
    private final int[] f_6566948 = new int[256];
    public double f_7426879;
    public double f_6671886;
    public double f_3925128;

    public C_5077341(Random random) {
        this.f_7426879 = random.nextDouble() * 256.0;
        this.f_6671886 = random.nextDouble() * 256.0;
        this.f_3925128 = random.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.f_6566948[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
            int l = this.f_6566948[j];
            this.f_6566948[j] = this.f_6566948[j + k];
            this.f_6566948[j + k] = l;
        }
    }

    public double m_1370863(double d, double e, double f, double g, double h) {
        double i = d + this.f_7426879;
        double j = e + this.f_6671886;
        double k = f + this.f_3925128;
        int l = MathHelper.floor(i);
        int m = MathHelper.floor(j);
        int n = MathHelper.floor(k);
        int o = l & 0xFF;
        int p = m & 0xFF;
        int q = n & 0xFF;
        double r = i - l;
        double s = j - m;
        double t = k - n;
        double u = MathHelper.m_5700508(r);
        double v = MathHelper.m_5700508(s);
        double w = MathHelper.m_5700508(t);
        if (g != 0.0) {
            double x = Math.min(h, s);
            double y = s - Math.floor(x / g) * g;
            return this.m_9734715(o, p, q, r, y, t, u, v, w);
        } else {
            return this.m_9734715(o, p, q, r, s, t, u, v, w);
        }
    }

    private static double m_7444832(int i, double d, double e, double f) {
        int j = i & 15;
        return SimplexNoise.dot(SimplexNoise.GRADIENTS[j], d, e, f);
    }

    private int m_6945318(int i) {
        return this.f_6566948[i & 0xFF];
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

