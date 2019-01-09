package net.minecraft.world.gen.noise;

import java.util.Random;
import net.minecraft.util.math.MathHelper;

public class SimplexNoise {
    protected static final int[][] GRADIENTS = new int[][]{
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
    private static final double SQRT_THREE = Math.sqrt(3.0);
    private static final double SKEW_FACTOR_2D = 0.5 * (SQRT_THREE - 1.0);
    private static final double UNSKEW_FACTOR_2D = (3.0 - SQRT_THREE) / 6.0;
    private final int[] permutations = new int[512];
    public final double offsetX;
    public final double offsetY;
    public final double offsetZ;

    public SimplexNoise(Random random) {
        this.offsetX = random.nextDouble() * 256.0;
        this.offsetY = random.nextDouble() * 256.0;
        this.offsetZ = random.nextDouble() * 256.0;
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

    private int m_55240220(int i) {
        return this.permutations[i & 0xFF];
    }

    protected static double dot(int[] is, double d, double e, double f) {
        return is[0] * d + is[1] * e + is[2] * f;
    }

    private double m_91725310(int i, double d, double e, double f, double g) {
        double h = g - d * d - e * e - f * f;
        double j;
        if (h < 0.0) {
            j = 0.0;
        } else {
            h *= h;
            j = h * h * dot(GRADIENTS[i], d, e, f);
        }

        return j;
    }

    public double getValue(double d, double e) {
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
        int x = this.m_55240220(v + this.m_55240220(w)) % 12;
        int y = this.m_55240220(v + n + this.m_55240220(w + o)) % 12;
        int z = this.m_55240220(v + 1 + this.m_55240220(w + 1)) % 12;
        double ab = this.m_91725310(x, l, m, 0.0, 0.5);
        double bb = this.m_91725310(y, r, s, 0.0, 0.5);
        double cb = this.m_91725310(z, t, u, 0.0, 0.5);
        return 70.0 * (ab + bb + cb);
    }
}

