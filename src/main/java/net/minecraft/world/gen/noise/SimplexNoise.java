package net.minecraft.world.gen.noise;

import java.util.Random;

public class SimplexNoise {
    private static final int[][] GRADIENTS = new int[][]{
        {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
    };
    public static final double SQRT_THREE = Math.sqrt(3.0);
    private final int[] permutations = new int[512];
    public double offsetX;
    public double offsetY;
    public double offsetZ;
    private static final double SKEW_FACTOR_2D = 0.5 * (SQRT_THREE - 1.0);
    private static final double UNSKEW_FACTOR_2D = (3.0 - SQRT_THREE) / 6.0;

    public SimplexNoise() {
        this(new Random());
    }

    public SimplexNoise(Random random) {
        this.offsetX = random.nextDouble() * 256.0;
        this.offsetY = random.nextDouble() * 256.0;
        this.offsetZ = random.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.permutations[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j) + j;
            int l = this.permutations[j];
            this.permutations[j] = this.permutations[k];
            this.permutations[k] = l;
            this.permutations[j + 256] = this.permutations[j];
        }
    }

    private static int fastFloor(double d) {
        return d > 0.0 ? (int)d : (int)d - 1;
    }

    private static double dot(int[] is, double d, double e) {
        return is[0] * d + is[1] * e;
    }

    public double getValue(double d, double e) {
        double f = 0.5 * (SQRT_THREE - 1.0);
        double g = (d + e) * f;
        int i = fastFloor(d + g);
        int j = fastFloor(e + g);
        double h = (3.0 - SQRT_THREE) / 6.0;
        double k = (i + j) * h;
        double l = i - k;
        double m = j - k;
        double n = d - l;
        double o = e - m;
        int p;
        int q;
        if (n > o) {
            p = 1;
            q = 0;
        } else {
            p = 0;
            q = 1;
        }

        double t = n - p + h;
        double u = o - q + h;
        double v = n - 1.0 + 2.0 * h;
        double w = o - 1.0 + 2.0 * h;
        int x = i & 0xFF;
        int y = j & 0xFF;
        int z = this.permutations[x + this.permutations[y]] % 12;
        int ab = this.permutations[x + p + this.permutations[y + q]] % 12;
        int bb = this.permutations[x + 1 + this.permutations[y + 1]] % 12;
        double cb = 0.5 - n * n - o * o;
        double db;
        if (cb < 0.0) {
            db = 0.0;
        } else {
            cb *= cb;
            db = cb * cb * dot(GRADIENTS[z], n, o);
        }

        double fb = 0.5 - t * t - u * u;
        double gb;
        if (fb < 0.0) {
            gb = 0.0;
        } else {
            fb *= fb;
            gb = fb * fb * dot(GRADIENTS[ab], t, u);
        }

        double ib = 0.5 - v * v - w * w;
        double jb;
        if (ib < 0.0) {
            jb = 0.0;
        } else {
            ib *= ib;
            jb = ib * ib * dot(GRADIENTS[bb], v, w);
        }

        return 70.0 * (db + gb + jb);
    }

    public void add(double[] ds, double d, double e, int i, int j, double f, double g, double h) {
        int k = 0;

        for (int l = 0; l < j; l++) {
            double m = (e + l) * g + this.offsetY;

            for (int n = 0; n < i; n++) {
                double o = (d + n) * f + this.offsetX;
                double p = (o + m) * SKEW_FACTOR_2D;
                int q = fastFloor(o + p);
                int r = fastFloor(m + p);
                double s = (q + r) * UNSKEW_FACTOR_2D;
                double t = q - s;
                double u = r - s;
                double v = o - t;
                double w = m - u;
                int x;
                int y;
                if (v > w) {
                    x = 1;
                    y = 0;
                } else {
                    x = 0;
                    y = 1;
                }

                double bb = v - x + UNSKEW_FACTOR_2D;
                double cb = w - y + UNSKEW_FACTOR_2D;
                double db = v - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
                double eb = w - 1.0 + 2.0 * UNSKEW_FACTOR_2D;
                int fb = q & 0xFF;
                int gb = r & 0xFF;
                int hb = this.permutations[fb + this.permutations[gb]] % 12;
                int ib = this.permutations[fb + x + this.permutations[gb + y]] % 12;
                int jb = this.permutations[fb + 1 + this.permutations[gb + 1]] % 12;
                double kb = 0.5 - v * v - w * w;
                double lb;
                if (kb < 0.0) {
                    lb = 0.0;
                } else {
                    kb *= kb;
                    lb = kb * kb * dot(GRADIENTS[hb], v, w);
                }

                double nb = 0.5 - bb * bb - cb * cb;
                double ob;
                if (nb < 0.0) {
                    ob = 0.0;
                } else {
                    nb *= nb;
                    ob = nb * nb * dot(GRADIENTS[ib], bb, cb);
                }

                double qb = 0.5 - db * db - eb * eb;
                double rb;
                if (qb < 0.0) {
                    rb = 0.0;
                } else {
                    qb *= qb;
                    rb = qb * qb * dot(GRADIENTS[jb], db, eb);
                }

                ds[k++] += 70.0 * (lb + ob + rb) * h;
            }
        }
    }
}

