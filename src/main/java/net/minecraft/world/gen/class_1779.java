package net.minecraft.world.gen;

import java.util.Random;

public class class_1779 extends AbstractNoiseGenerator {
    private final int[] field_7551 = new int[512];
    public double field_7548;
    public double field_7549;
    public double field_7550;
    private static final double[] field_7552 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] field_7553 = new double[]{1.0, 1.0, -1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0};
    private static final double[] field_7554 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};
    private static final double[] field_7555 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] field_7556 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};

    public class_1779() {
        this(new Random());
    }

    public class_1779(Random random) {
        this.field_7548 = random.nextDouble() * 256.0;
        this.field_7549 = random.nextDouble() * 256.0;
        this.field_7550 = random.nextDouble() * 256.0;
        int i = 0;

        while (i < 256) {
            this.field_7551[i] = i++;
        }

        for (int j = 0; j < 256; j++) {
            int k = random.nextInt(256 - j) + j;
            int l = this.field_7551[j];
            this.field_7551[j] = this.field_7551[k];
            this.field_7551[k] = l;
            this.field_7551[j + 256] = this.field_7551[j];
        }
    }

    public final double method_6578(double d, double e, double f) {
        return e + d * (f - e);
    }

    public final double method_6575(int i, double d, double e) {
        int j = i & 15;
        return field_7555[j] * d + field_7556[j] * e;
    }

    public final double method_6576(int i, double d, double e, double f) {
        int j = i & 15;
        return field_7552[j] * d + field_7553[j] * e + field_7554[j] * f;
    }

    public void method_6577(double[] ds, double d, double e, double f, int i, int j, int k, double g, double h, double l, double m) {
        if (j == 1) {
            int n = 0;
            int o = 0;
            int p = 0;
            int q = 0;
            double r = 0.0;
            double s = 0.0;
            int t = 0;
            double u = 1.0 / m;

            for (int v = 0; v < i; v++) {
                double w = d + v * g + this.field_7548;
                int x = (int)w;
                if (w < x) {
                    x--;
                }

                int y = x & 0xFF;
                w -= x;
                double z = w * w * w * (w * (w * 6.0 - 15.0) + 10.0);

                for (int ab = 0; ab < k; ab++) {
                    double bb = f + ab * l + this.field_7550;
                    int cb = (int)bb;
                    if (bb < cb) {
                        cb--;
                    }

                    int db = cb & 0xFF;
                    bb -= cb;
                    double eb = bb * bb * bb * (bb * (bb * 6.0 - 15.0) + 10.0);
                    n = this.field_7551[y] + 0;
                    o = this.field_7551[n] + db;
                    p = this.field_7551[y + 1] + 0;
                    q = this.field_7551[p] + db;
                    r = this.method_6578(z, this.method_6575(this.field_7551[o], w, bb), this.method_6576(this.field_7551[q], w - 1.0, 0.0, bb));
                    s = this.method_6578(
                        z, this.method_6576(this.field_7551[o + 1], w, 0.0, bb - 1.0), this.method_6576(this.field_7551[q + 1], w - 1.0, 0.0, bb - 1.0)
                    );
                    double fb = this.method_6578(eb, r, s);
                    ds[t++] += fb * u;
                }
            }
        } else {
            int gb = 0;
            double hb = 1.0 / m;
            int ib = -1;
            int jb = 0;
            int kb = 0;
            int lb = 0;
            int mb = 0;
            int nb = 0;
            int ob = 0;
            double pb = 0.0;
            double qb = 0.0;
            double rb = 0.0;
            double sb = 0.0;

            for (int tb = 0; tb < i; tb++) {
                double ub = d + tb * g + this.field_7548;
                int vb = (int)ub;
                if (ub < vb) {
                    vb--;
                }

                int wb = vb & 0xFF;
                ub -= vb;
                double xb = ub * ub * ub * (ub * (ub * 6.0 - 15.0) + 10.0);

                for (int yb = 0; yb < k; yb++) {
                    double zb = f + yb * l + this.field_7550;
                    int ac = (int)zb;
                    if (zb < ac) {
                        ac--;
                    }

                    int bc = ac & 0xFF;
                    zb -= ac;
                    double cc = zb * zb * zb * (zb * (zb * 6.0 - 15.0) + 10.0);

                    for (int dc = 0; dc < j; dc++) {
                        double ec = e + dc * h + this.field_7549;
                        int fc = (int)ec;
                        if (ec < fc) {
                            fc--;
                        }

                        int gc = fc & 0xFF;
                        ec -= fc;
                        double hc = ec * ec * ec * (ec * (ec * 6.0 - 15.0) + 10.0);
                        if (dc == 0 || gc != ib) {
                            ib = gc;
                            jb = this.field_7551[wb] + gc;
                            kb = this.field_7551[jb] + bc;
                            lb = this.field_7551[jb + 1] + bc;
                            mb = this.field_7551[wb + 1] + gc;
                            nb = this.field_7551[mb] + bc;
                            ob = this.field_7551[mb + 1] + bc;
                            pb = this.method_6578(
                                xb, this.method_6576(this.field_7551[kb], ub, ec, zb), this.method_6576(this.field_7551[nb], ub - 1.0, ec, zb)
                            );
                            qb = this.method_6578(
                                xb, this.method_6576(this.field_7551[lb], ub, ec - 1.0, zb), this.method_6576(this.field_7551[ob], ub - 1.0, ec - 1.0, zb)
                            );
                            rb = this.method_6578(
                                xb,
                                this.method_6576(this.field_7551[kb + 1], ub, ec, zb - 1.0),
                                this.method_6576(this.field_7551[nb + 1], ub - 1.0, ec, zb - 1.0)
                            );
                            sb = this.method_6578(
                                xb,
                                this.method_6576(this.field_7551[lb + 1], ub, ec - 1.0, zb - 1.0),
                                this.method_6576(this.field_7551[ob + 1], ub - 1.0, ec - 1.0, zb - 1.0)
                            );
                        }

                        double ic = this.method_6578(hc, pb, qb);
                        double jc = this.method_6578(hc, rb, sb);
                        double kc = this.method_6578(cc, ic, jc);
                        ds[gb++] += kc * hb;
                    }
                }
            }
        }
    }
}

