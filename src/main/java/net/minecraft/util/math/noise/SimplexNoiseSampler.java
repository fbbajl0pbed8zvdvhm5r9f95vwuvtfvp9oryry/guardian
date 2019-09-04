package net.minecraft.util.math.noise;

import java.util.Random;
import net.minecraft.util.math.MathHelper;

public class SimplexNoiseSampler {
    protected static final int[][] gradients = new int[][]{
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
    private static final double sqrt3 = Math.sqrt(3.0);
    private static final double SKEW_FACTOR_2D = 0.5 * (sqrt3 - 1.0);
    private static final double UNSKEW_FACTOR_2D = (3.0 - sqrt3) / 6.0;
    private final int[] permutations = new int[512];
    public final double originX;
    public final double originY;
    public final double originZ;

    public SimplexNoiseSampler(Random random) {
        this.originX = random.nextDouble() * 256.0;
        this.originY = random.nextDouble() * 256.0;
        this.originZ = random.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.permutations[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
            int l = this.permutations[j];
            this.permutations[j] = this.permutations[k + j];
            this.permutations[k + j] = l;
        }
    }

    private int getGradient(int i) {
        return this.permutations[i & 0xFF];
    }

    protected static double dot(int[] is, double d, double e, double f) {
        return is[0] * d + is[1] * e + is[2] * f;
    }

    private double grad(int i, double d, double e, double f, double g) {
        double h = g - d * d - e * e - f * f;
        double j;
        if (h < 0.0) {
            j = 0.0;
        } else {
            h *= h;
            j = h * h * dot(gradients[i], d, e, f);
        }

        return j;
    }

    public double sample(double d, double e) {
        double f = (d + e) * SKEW_FACTOR_2D;
        int i = MathHelper.floor(d + f);
        int j = MathHelper.floor(e + f);
        double g = (i + j) * UNSKEW_FACTOR_2D;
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

        double r = l - n + UNSKEW_FACTOR_2D;
        double s = m - o + UNSKEW_FACTOR_2D;
        double t = l - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
        double u = m - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
        int v = i & 0xFF;
        int w = j & 0xFF;
        int x = this.getGradient(v + this.getGradient(w)) % 12;
        int y = this.getGradient(v + n + this.getGradient(w + o)) % 12;
        int z = this.getGradient(v + 1 + this.getGradient(w + 1)) % 12;
        double ab = this.grad(x, l, m, 0.0, 0.5);
        double bb = this.grad(y, r, s, 0.0, 0.5);
        double cb = this.grad(z, t, u, 0.0, 0.5);
        return 70.0 * (ab + bb + cb);
    }

    public double method_22416(double d, double e, double f) {
        double g = 0.3333333333333333;
        double h = (d + e + f) * 0.3333333333333333;
        int i = MathHelper.floor(d + h);
        int j = MathHelper.floor(e + h);
        int k = MathHelper.floor(f + h);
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
        int pc = this.getGradient(mc + this.getGradient(nc + this.getGradient(oc))) % 12;
        int qc = this.getGradient(mc + t + this.getGradient(nc + u + this.getGradient(oc + v))) % 12;
        int rc = this.getGradient(mc + w + this.getGradient(nc + x + this.getGradient(oc + y))) % 12;
        int sc = this.getGradient(mc + 1 + this.getGradient(nc + 1 + this.getGradient(oc + 1))) % 12;
        double tc = this.grad(pc, q, r, s, 0.6);
        double uc = this.grad(qc, dc, ec, fc, 0.6);
        double vc = this.grad(rc, gc, hc, ic, 0.6);
        double wc = this.grad(sc, jc, kc, lc, 0.6);
        return 32.0 * (tc + uc + vc + wc);
    }
}

