package net.minecraft.world.level.levelgen.synth;

import java.util.Random;
import net.minecraft.util.Mth;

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

    public SimplexNoise(Random random) {
        this.xo = random.nextDouble() * 256.0;
        this.yo = random.nextDouble() * 256.0;
        this.zo = random.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.p[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j);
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
}

