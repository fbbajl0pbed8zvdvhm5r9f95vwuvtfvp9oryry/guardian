package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;

public class SimplexNoise {
    protected static final int[][] GRADIENT = new int[][]{{1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}, {1, 1, 0}, {0, -1, 1}, {-1, 1, 0}, {0, -1, -1}};
    private static final double SQRT_3 = Math.sqrt(3.0);
    private static final double F2;
    private static final double G2;
    private final int[] p = new int[512];
    public final double xo;
    public final double yo;
    public final double zo;

    public SimplexNoise(RandomSource randomSource) {
        this.xo = randomSource.nextDouble() * 256.0;
        this.yo = randomSource.nextDouble() * 256.0;
        this.zo = randomSource.nextDouble() * 256.0;

        int j;
        for(j = 0; j < 256; this.p[j] = j++) {
        }

        for(j = 0; j < 256; ++j) {
            int k = randomSource.nextInt(256 - j);
            int l = this.p[j];
            this.p[j] = this.p[k + j];
            this.p[k + j] = l;
        }

    }

    private int p(int i) {
        return this.p[i & 255];
    }

    protected static double dot(int[] is, double d, double e, double f) {
        return (double)is[0] * d + (double)is[1] * e + (double)is[2] * f;
    }

    private double getCornerNoise3D(int i, double d, double e, double f, double g) {
        double h = g - d * d - e * e - f * f;
        double k;
        if (h < 0.0) {
            k = 0.0;
        } else {
            h *= h;
            k = h * h * dot(GRADIENT[i], d, e, f);
        }

        return k;
    }

    public double getValue(double d, double e) {
        double f = (d + e) * F2;
        int i = Mth.floor(d + f);
        int j = Mth.floor(e + f);
        double g = (double)(i + j) * G2;
        double h = (double)i - g;
        double k = (double)j - g;
        double l = d - h;
        double m = e - k;
        byte p;
        byte q;
        if (l > m) {
            p = 1;
            q = 0;
        } else {
            p = 0;
            q = 1;
        }

        double r = l - (double)p + G2;
        double s = m - (double)q + G2;
        double t = l - 1.0 + 2.0 * G2;
        double u = m - 1.0 + 2.0 * G2;
        int v = i & 255;
        int w = j & 255;
        int x = this.p(v + this.p(w)) % 12;
        int y = this.p(v + p + this.p(w + q)) % 12;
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
        double m = (double)(i + j + k) * 0.16666666666666666;
        double n = (double)i - m;
        double o = (double)j - m;
        double p = (double)k - m;
        double q = d - n;
        double r = e - o;
        double s = f - p;
        byte z;
        byte ab;
        byte bb;
        byte cb;
        byte db;
        byte cc;
        if (q >= r) {
            if (r >= s) {
                z = 1;
                ab = 0;
                bb = 0;
                cb = 1;
                db = 1;
                cc = 0;
            } else if (q >= s) {
                z = 1;
                ab = 0;
                bb = 0;
                cb = 1;
                db = 0;
                cc = 1;
            } else {
                z = 0;
                ab = 0;
                bb = 1;
                cb = 1;
                db = 0;
                cc = 1;
            }
        } else if (r < s) {
            z = 0;
            ab = 0;
            bb = 1;
            cb = 0;
            db = 1;
            cc = 1;
        } else if (q < s) {
            z = 0;
            ab = 1;
            bb = 0;
            cb = 0;
            db = 1;
            cc = 1;
        } else {
            z = 0;
            ab = 1;
            bb = 0;
            cb = 1;
            db = 1;
            cc = 0;
        }

        double dc = q - (double)z + 0.16666666666666666;
        double ec = r - (double)ab + 0.16666666666666666;
        double fc = s - (double)bb + 0.16666666666666666;
        double gc = q - (double)cb + 0.3333333333333333;
        double hc = r - (double)db + 0.3333333333333333;
        double ic = s - (double)cc + 0.3333333333333333;
        double jc = q - 1.0 + 0.5;
        double kc = r - 1.0 + 0.5;
        double lc = s - 1.0 + 0.5;
        int mc = i & 255;
        int nc = j & 255;
        int oc = k & 255;
        int pc = this.p(mc + this.p(nc + this.p(oc))) % 12;
        int qc = this.p(mc + z + this.p(nc + ab + this.p(oc + bb))) % 12;
        int rc = this.p(mc + cb + this.p(nc + db + this.p(oc + cc))) % 12;
        int sc = this.p(mc + 1 + this.p(nc + 1 + this.p(oc + 1))) % 12;
        double tc = this.getCornerNoise3D(pc, q, r, s, 0.6);
        double uc = this.getCornerNoise3D(qc, dc, ec, fc, 0.6);
        double vc = this.getCornerNoise3D(rc, gc, hc, ic, 0.6);
        double wc = this.getCornerNoise3D(sc, jc, kc, lc, 0.6);
        return 32.0 * (tc + uc + vc + wc);
    }

    static {
        F2 = 0.5 * (SQRT_3 - 1.0);
        G2 = (3.0 - SQRT_3) / 6.0;
    }
}

