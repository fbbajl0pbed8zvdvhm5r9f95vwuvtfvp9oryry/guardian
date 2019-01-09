package net.minecraft.unmapped;

import java.util.Random;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.gen.noise.SimplexNoise;

public final class C_44925771 {
    private final byte[] f_30964648;
    public final double f_84486225;
    public final double f_55687024;
    public final double f_20923414;

    public C_44925771(Random random) {
        this.f_84486225 = random.nextDouble() * 256.0;
        this.f_55687024 = random.nextDouble() * 256.0;
        this.f_20923414 = random.nextDouble() * 256.0;
        this.f_30964648 = new byte[256];

        for (int i = 0; i < 256; i++) {
            this.f_30964648[i] = (byte)i;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
            byte b = this.f_30964648[j];
            this.f_30964648[j] = this.f_30964648[j + k];
            this.f_30964648[j + k] = b;
        }
    }

    public double m_68123058(double d, double e, double f, double g, double h) {
        double i = d + this.f_84486225;
        double j = e + this.f_55687024;
        double k = f + this.f_20923414;
        int l = MathHelper.floor(i);
        int m = MathHelper.floor(j);
        int n = MathHelper.floor(k);
        double o = i - l;
        double p = j - m;
        double q = k - n;
        double r = MathHelper.m_14867786(o);
        double s = MathHelper.m_14867786(p);
        double t = MathHelper.m_14867786(q);
        double v;
        if (g != 0.0) {
            double u = Math.min(h, p);
            v = MathHelper.floor(u / g) * g;
        } else {
            v = 0.0;
        }

        return this.m_03782443(l, m, n, o, p - v, q, r, s, t);
    }

    private static double m_97555593(int i, double d, double e, double f) {
        int j = i & 15;
        return SimplexNoise.dot(SimplexNoise.GRADIENTS[j], d, e, f);
    }

    private int m_45555122(int i) {
        return this.f_30964648[i & 0xFF] & 0xFF;
    }

    public double m_03782443(int i, int j, int k, double d, double e, double f, double g, double h, double l) {
        int m = this.m_45555122(i) + j;
        int n = this.m_45555122(m) + k;
        int o = this.m_45555122(m + 1) + k;
        int p = this.m_45555122(i + 1) + j;
        int q = this.m_45555122(p) + k;
        int r = this.m_45555122(p + 1) + k;
        double s = m_97555593(this.m_45555122(n), d, e, f);
        double t = m_97555593(this.m_45555122(q), d - 1.0, e, f);
        double u = m_97555593(this.m_45555122(o), d, e - 1.0, f);
        double v = m_97555593(this.m_45555122(r), d - 1.0, e - 1.0, f);
        double w = m_97555593(this.m_45555122(n + 1), d, e, f - 1.0);
        double x = m_97555593(this.m_45555122(q + 1), d - 1.0, e, f - 1.0);
        double y = m_97555593(this.m_45555122(o + 1), d, e - 1.0, f - 1.0);
        double z = m_97555593(this.m_45555122(r + 1), d - 1.0, e - 1.0, f - 1.0);
        return MathHelper.m_68862827(g, h, l, s, t, u, v, w, x, y, z);
    }
}

