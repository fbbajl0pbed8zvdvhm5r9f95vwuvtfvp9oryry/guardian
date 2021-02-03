package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;

public class SimplexNoise {
    protected static final int[][] GRADIENT = new int[][]{
        {1, 1, 0},
        {-1, 1, 0},
        {1, -1, 0},
        {-1, -1, 0},
        {1, 0, 1},
        {-1, 0, 1},
        {1, 0, -1},
        {-1, 0, -1},
        {0, 1, 1},
        {0, -1, 1},
        {0, 1, -1},
        {0, -1, -1},
        {1, 1, 0},
        {0, -1, 1},
        {-1, 1, 0},
        {0, -1, -1}
    };
    private static final double SQRT_3 = Math.sqrt(3.0);
    private static final double F2 = 0.5 * (SQRT_3 - 1.0);
    private static final double G2 = (3.0 - SQRT_3) / 6.0;
    private final int[] p = new int[512];
    public final double xo;
    public final double yo;
    public final double zo;

    public SimplexNoise(RandomSource randomSource) {
        this.xo = randomSource.nextDouble() * 256.0;
        this.yo = randomSource.nextDouble() * 256.0;
        this.zo = randomSource.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.p[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = randomSource.nextInt(256 - j);
            int l = this.p[j];
            this.p[j] = this.p[k + j];
            this.p[k + j] = l;
        }
    }

    private int p(int i) {
        return this.p[i & 0xFF];
    }

    protected static double dot(int[] is, double d, double e, double f) {
        return is[0] * d + is[1] * e + is[2] * f;
    }

    private double getCornerNoise3D(int i, double d, double e, double f, double g) {
        double h = g - d * d - e * e - f * f;
        double j;
        if (h < 0.0) {
            j = 0.0;
        } else {
            h *= h;
            j = h * h * dot(GRADIENT[i], d, e, f);
        }

        return j;
    }

    public double getValue(double d, double e) {
        double f = (d + e) * F2;
        int i = Mth.floor(d + f);
        int j = Mth.floor(e + f);
        double g = (i + j) * G2;
        double h = i - g;
        double k = j - g;
        double l = d - h;
        double m = e - k;
        int n;
        int o;
        if (l > m) {
            n = 1;
            o = 0;
        } else {
            n = 0;
            o = 1;
        }

        double r = l - n + G2;
        double s = m - o + G2;
        double t = l - 1.0 + 2.0 * G2;
        double u = m - 1.0 + 2.0 * G2;
        int v = i & 0xFF;
        int w = j & 0xFF;
        int x = this.p(v + this.p(w)) % 12;
        int y = this.p(v + n + this.p(w + o)) % 12;
        int z = this.p(v + 1 + this.p(w + 1)) % 12;
        double ab = this.getCornerNoise3D(x, l, m, 0.0, 0.5);
        double bb = this.getCornerNoise3D(y, r, s, 0.0, 0.5);
        double cb = this.getCornerNoise3D(z, t, u, 0.0, 0.5);
        return 70.0 * (ab + bb + cb);
    }

    public double getValue(double d, double e, double f) {
        double g = 0.3333333333333333;
        double h = (d + e + f) * 0.3333333333333333;
        int i = Mth.floor(d + h);
        int j = Mth.floor(e + h);
        int k = Mth.floor(f + h);
        double l = 0.16666666666666666;
        double m = (i + j + k) * 0.16666666666666666;
        double n = i - m;
        double o = j - m;
        double p = k - m;
        double q = d - n;
        double r = e - o;
        double s = f - p;
        int t;
        int u;
        int v;
        int w;
        int x;
        int y;
        if (q >= r) {
            if (r >= s) {
                t = 1;
                u = 0;
                v = 0;
                w = 1;
                x = 1;
                y = 0;
            } else if (q >= s) {
                t = 1;
                u = 0;
                v = 0;
                w = 1;
                x = 0;
                y = 1;
            } else {
                t = 0;
                u = 0;
                v = 1;
                w = 1;
                x = 0;
                y = 1;
            }
        } else if (r < s) {
            t = 0;
            u = 0;
            v = 1;
            w = 0;
            x = 1;
            y = 1;
        } else if (q < s) {
            t = 0;
            u = 1;
            v = 0;
            w = 0;
            x = 1;
            y = 1;
        } else {
            t = 0;
            u = 1;
            v = 0;
            w = 1;
            x = 1;
            y = 0;
        }

        double dc = q - t + 0.16666666666666666;
        double ec = r - u + 0.16666666666666666;
        double fc = s - v + 0.16666666666666666;
        double gc = q - w + 0.3333333333333333;
        double hc = r - x + 0.3333333333333333;
        double ic = s - y + 0.3333333333333333;
        double jc = q - 1.0 + 0.5;
        double kc = r - 1.0 + 0.5;
        double lc = s - 1.0 + 0.5;
        int mc = i & 0xFF;
        int nc = j & 0xFF;
        int oc = k & 0xFF;
        int pc = this.p(mc + this.p(nc + this.p(oc))) % 12;
        int qc = this.p(mc + t + this.p(nc + u + this.p(oc + v))) % 12;
        int rc = this.p(mc + w + this.p(nc + x + this.p(oc + y))) % 12;
        int sc = this.p(mc + 1 + this.p(nc + 1 + this.p(oc + 1))) % 12;
        double tc = this.getCornerNoise3D(pc, q, r, s, 0.6);
        double uc = this.getCornerNoise3D(qc, dc, ec, fc, 0.6);
        double vc = this.getCornerNoise3D(rc, gc, hc, ic, 0.6);
        double wc = this.getCornerNoise3D(sc, jc, kc, lc, 0.6);
        return 32.0 * (tc + uc + vc + wc);
    }
}

