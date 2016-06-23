package net.minecraft.util.math.noise;

import java.util.Random;

public class NoiseSampler {
    private static final int[][] field_7564 = new int[][]{
        {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
    };
    public static final double SQRT3 = Math.sqrt(3.0);
    private final int[] permutations = new int[512];
    public double field_7561;
    public double field_7562;
    public double field_7563;
    private static final double field_7566 = 0.5 * (SQRT3 - 1.0);
    private static final double field_7567 = (3.0 - SQRT3) / 6.0;

    public NoiseSampler() {
        this(new Random());
    }

    public NoiseSampler(Random random) {
        this.field_7561 = random.nextDouble() * 256.0;
        this.field_7562 = random.nextDouble() * 256.0;
        this.field_7563 = random.nextDouble() * 256.0;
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

    private static int method_6582(double d) {
        return d > 0.0 ? (int)d : (int)d - 1;
    }

    private static double method_6585(int[] is, double d, double e) {
        return is[0] * d + is[1] * e;
    }

    public double sample(double x, double y) {
        double d = 0.5 * (SQRT3 - 1.0);
        double e = (x + y) * d;
        int i = method_6582(x + e);
        int j = method_6582(y + e);
        double f = (3.0 - SQRT3) / 6.0;
        double g = (i + j) * f;
        double h = i - g;
        double k = j - g;
        double l = x - h;
        double m = y - k;
        int n;
        int o;
        if (l > m) {
            n = 1;
            o = 0;
        } else {
            n = 0;
            o = 1;
        }

        double r = l - n + f;
        double s = m - o + f;
        double t = l - 1.0 + 2.0 * f;
        double u = m - 1.0 + 2.0 * f;
        int v = i & 0xFF;
        int w = j & 0xFF;
        int z = this.permutations[v + this.permutations[w]] % 12;
        int ab = this.permutations[v + n + this.permutations[w + o]] % 12;
        int bb = this.permutations[v + 1 + this.permutations[w + 1]] % 12;
        double cb = 0.5 - l * l - m * m;
        double db;
        if (cb < 0.0) {
            db = 0.0;
        } else {
            cb *= cb;
            db = cb * cb * method_6585(field_7564[z], l, m);
        }

        double fb = 0.5 - r * r - s * s;
        double gb;
        if (fb < 0.0) {
            gb = 0.0;
        } else {
            fb *= fb;
            gb = fb * fb * method_6585(field_7564[ab], r, s);
        }

        double ib = 0.5 - t * t - u * u;
        double jb;
        if (ib < 0.0) {
            jb = 0.0;
        } else {
            ib *= ib;
            jb = ib * ib * method_6585(field_7564[bb], t, u);
        }

        return 70.0 * (db + gb + jb);
    }

    public void method_6584(double[] ds, double d, double e, int i, int j, double f, double g, double h) {
        int k = 0;

        for (int l = 0; l < j; l++) {
            double m = (e + l) * g + this.field_7562;

            for (int n = 0; n < i; n++) {
                double o = (d + n) * f + this.field_7561;
                double p = (o + m) * field_7566;
                int q = method_6582(o + p);
                int r = method_6582(m + p);
                double s = (q + r) * field_7567;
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

                double bb = v - x + field_7567;
                double cb = w - y + field_7567;
                double db = v - 1.0 + 2.0 * field_7567;
                double eb = w - 1.0 + 2.0 * field_7567;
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
                    lb = kb * kb * method_6585(field_7564[hb], v, w);
                }

                double nb = 0.5 - bb * bb - cb * cb;
                double ob;
                if (nb < 0.0) {
                    ob = 0.0;
                } else {
                    nb *= nb;
                    ob = nb * nb * method_6585(field_7564[ib], bb, cb);
                }

                double qb = 0.5 - db * db - eb * eb;
                double rb;
                if (qb < 0.0) {
                    rb = 0.0;
                } else {
                    qb *= qb;
                    rb = qb * qb * method_6585(field_7564[jb], db, eb);
                }

                ds[k++] += 70.0 * (lb + ob + rb) * h;
            }
        }
    }
}

