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

    private int getGradient(int hash) {
        return this.permutations[hash & 0xFF];
    }

    protected static double dot(int[] gArr, double x, double y, double z) {
        return gArr[0] * x + gArr[1] * y + gArr[2] * z;
    }

    private double grad(int hash, double x, double y, double z, double d) {
        double e = d - x * x - y * y - z * z;
        double f;
        if (e < 0.0) {
            f = 0.0;
        } else {
            e *= e;
            f = e * e * dot(gradients[hash], x, y, z);
        }

        return f;
    }

    public double sample(double x, double y) {
        double d = (x + y) * SKEW_FACTOR_2D;
        int i = MathHelper.floor(x + d);
        int j = MathHelper.floor(y + d);
        double e = (i + j) * UNSKEW_FACTOR_2D;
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

        double p = h - l + UNSKEW_FACTOR_2D;
        double q = k - m + UNSKEW_FACTOR_2D;
        double r = h - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
        double s = k - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
        int t = i & 0xFF;
        int u = j & 0xFF;
        int v = this.getGradient(t + this.getGradient(u)) % 12;
        int w = this.getGradient(t + l + this.getGradient(u + m)) % 12;
        int z = this.getGradient(t + 1 + this.getGradient(u + 1)) % 12;
        double ab = this.grad(v, h, k, 0.0, 0.5);
        double bb = this.grad(w, p, q, 0.0, 0.5);
        double cb = this.grad(z, r, s, 0.0, 0.5);
        return 70.0 * (ab + bb + cb);
    }
}

