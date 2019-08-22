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
}

