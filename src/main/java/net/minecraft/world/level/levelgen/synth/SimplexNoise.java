package net.minecraft.world.level.levelgen.synth;

import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.RandomSource;

/**
 * A generator for a single octave of Simplex noise.
 */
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
    /**
     * A permutation array used in noise generation.
     * This is populated with the values [0, 256) and shuffled. Despite the array declared as 512 length, only the first 256 values are used.
     * 
     * @see #p(int)
     */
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

    private int p(int index) {
        return this.p[index & 0xFF];
    }

    /**
     * @return The dot product of the provided three dimensional gradient vector and the vector (x, y, z)
     */
    protected static double dot(int[] gradient, double x, double y, double z) {
        return gradient[0] * x + gradient[1] * y + gradient[2] * z;
    }

    private double getCornerNoise3D(int gradientIndex, double x, double y, double z, double offset) {
        double d = offset - x * x - y * y - z * z;
        double e;
        if (d < 0.0) {
            e = 0.0;
        } else {
            d *= d;
            e = d * d * dot(GRADIENT[gradientIndex], x, y, z);
        }

        return e;
    }

    public double getValue(double x, double y) {
        double d = (x + y) * F2;
        int i = Mth.floor(x + d);
        int j = Mth.floor(y + d);
        double e = (i + j) * G2;
        double f = i - e;
        double g = j - e;
        double h = x - f;
        double k = y - g;
        int l;
        int m;
        if (h > k) {
            l = 1;
            m = 0;
        } else {
            l = 0;
            m = 1;
        }

        double p = h - l + G2;
        double q = k - m + G2;
        double r = h - 1.0 + 2.0 * G2;
        double s = k - 1.0 + 2.0 * G2;
        int t = i & 0xFF;
        int u = j & 0xFF;
        int v = this.p(t + this.p(u)) % 12;
        int w = this.p(t + l + this.p(u + m)) % 12;
        int z = this.p(t + 1 + this.p(u + 1)) % 12;
        double ab = this.getCornerNoise3D(v, h, k, 0.0, 0.5);
        double bb = this.getCornerNoise3D(w, p, q, 0.0, 0.5);
        double cb = this.getCornerNoise3D(z, r, s, 0.0, 0.5);
        return 70.0 * (ab + bb + cb);
    }

    public double getValue(double x, double y, double z) {
        double d = 0.3333333333333333;
        double e = (x + y + z) * 0.3333333333333333;
        int i = Mth.floor(x + e);
        int j = Mth.floor(y + e);
        int k = Mth.floor(z + e);
        double f = 0.16666666666666666;
        double g = (i + j + k) * 0.16666666666666666;
        double h = i - g;
        double l = j - g;
        double m = k - g;
        double n = x - h;
        double o = y - l;
        double p = z - m;
        int q;
        int r;
        int s;
        int t;
        int u;
        int v;
        if (n >= o) {
            if (o >= p) {
                q = 1;
                r = 0;
                s = 0;
                t = 1;
                u = 1;
                v = 0;
            } else if (n >= p) {
                q = 1;
                r = 0;
                s = 0;
                t = 1;
                u = 0;
                v = 1;
            } else {
                q = 0;
                r = 0;
                s = 1;
                t = 1;
                u = 0;
                v = 1;
            }
        } else if (o < p) {
            q = 0;
            r = 0;
            s = 1;
            t = 0;
            u = 1;
            v = 1;
        } else if (n < p) {
            q = 0;
            r = 1;
            s = 0;
            t = 0;
            u = 1;
            v = 1;
        } else {
            q = 0;
            r = 1;
            s = 0;
            t = 1;
            u = 1;
            v = 0;
        }

        double dc = n - q + 0.16666666666666666;
        double ec = o - r + 0.16666666666666666;
        double fc = p - s + 0.16666666666666666;
        double gc = n - t + 0.3333333333333333;
        double hc = o - u + 0.3333333333333333;
        double ic = p - v + 0.3333333333333333;
        double jc = n - 1.0 + 0.5;
        double kc = o - 1.0 + 0.5;
        double lc = p - 1.0 + 0.5;
        int mc = i & 0xFF;
        int nc = j & 0xFF;
        int oc = k & 0xFF;
        int pc = this.p(mc + this.p(nc + this.p(oc))) % 12;
        int qc = this.p(mc + q + this.p(nc + r + this.p(oc + s))) % 12;
        int rc = this.p(mc + t + this.p(nc + u + this.p(oc + v))) % 12;
        int sc = this.p(mc + 1 + this.p(nc + 1 + this.p(oc + 1))) % 12;
        double tc = this.getCornerNoise3D(pc, n, o, p, 0.6);
        double uc = this.getCornerNoise3D(qc, dc, ec, fc, 0.6);
        double vc = this.getCornerNoise3D(rc, gc, hc, ic, 0.6);
        double wc = this.getCornerNoise3D(sc, jc, kc, lc, 0.6);
        return 32.0 * (tc + uc + vc + wc);
    }
}

