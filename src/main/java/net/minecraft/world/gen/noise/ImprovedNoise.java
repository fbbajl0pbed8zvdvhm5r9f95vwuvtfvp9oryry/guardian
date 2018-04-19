package net.minecraft.world.gen.noise;

import java.util.Random;

public class ImprovedNoise extends Noise {
    private final int[] permutations = new int[512];
    public double offsetX;
    public double offsetY;
    public double offsetZ;
    private static final double[] SEED_POOL_0 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] SEED_POOL_1 = new double[]{1.0, 1.0, -1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0};
    private static final double[] SEED_POOL_2 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};
    private static final double[] SEED_POOL_3 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] SEED_POOL_4 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};

    public ImprovedNoise(Random random) {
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

    public double getNoise(double d, double e, double f) {
        double g = d + this.offsetX;
        double h = e + this.offsetY;
        double i = f + this.offsetZ;
        int j = (int)g;
        int k = (int)h;
        int l = (int)i;
        if (g < j) {
            j--;
        }

        if (h < k) {
            k--;
        }

        if (i < l) {
            l--;
        }

        int m = j & 0xFF;
        int n = k & 0xFF;
        int o = l & 0xFF;
        g -= j;
        h -= k;
        i -= l;
        double p = g * g * g * (g * (g * 6.0 - 15.0) + 10.0);
        double q = h * h * h * (h * (h * 6.0 - 15.0) + 10.0);
        double r = i * i * i * (i * (i * 6.0 - 15.0) + 10.0);
        int s = this.permutations[m] + n;
        int t = this.permutations[s] + o;
        int u = this.permutations[s + 1] + o;
        int v = this.permutations[m + 1] + n;
        int w = this.permutations[v] + o;
        int x = this.permutations[v + 1] + o;
        return this.lerp(
            r,
            this.lerp(
                q,
                this.lerp(p, this.gradientDot(this.permutations[t], g, h, i), this.gradientDot(this.permutations[w], g - 1.0, h, i)),
                this.lerp(p, this.gradientDot(this.permutations[u], g, h - 1.0, i), this.gradientDot(this.permutations[x], g - 1.0, h - 1.0, i))
            ),
            this.lerp(
                q,
                this.lerp(p, this.gradientDot(this.permutations[t + 1], g, h, i - 1.0), this.gradientDot(this.permutations[w + 1], g - 1.0, h, i - 1.0)),
                this.lerp(
                    p, this.gradientDot(this.permutations[u + 1], g, h - 1.0, i - 1.0), this.gradientDot(this.permutations[x + 1], g - 1.0, h - 1.0, i - 1.0)
                )
            )
        );
    }

    public final double lerp(double d, double e, double f) {
        return e + d * (f - e);
    }

    public final double gradientDot(int i, double d, double e) {
        int j = i & 15;
        return SEED_POOL_3[j] * d + SEED_POOL_4[j] * e;
    }

    public final double gradientDot(int i, double d, double e, double f) {
        int j = i & 15;
        return SEED_POOL_0[j] * d + SEED_POOL_1[j] * e + SEED_POOL_2[j] * f;
    }

    public double noise(double d, double e) {
        return this.getNoise(d, e, 0.0);
    }

    public double noise(double d, double e, double f) {
        return this.getNoise(d, e, f);
    }

    public void add(double[] ds, double d, double e, double f, int i, int j, int k, double g, double h, double l, double m) {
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
                double w = d + v * g + this.offsetX;
                int x = (int)w;
                if (w < x) {
                    x--;
                }

                int y = x & 0xFF;
                w -= x;
                double z = w * w * w * (w * (w * 6.0 - 15.0) + 10.0);

                for (int ab = 0; ab < k; ab++) {
                    double bb = f + ab * l + this.offsetZ;
                    int cb = (int)bb;
                    if (bb < cb) {
                        cb--;
                    }

                    int db = cb & 0xFF;
                    bb -= cb;
                    double eb = bb * bb * bb * (bb * (bb * 6.0 - 15.0) + 10.0);
                    n = this.permutations[y] + 0;
                    o = this.permutations[n] + db;
                    p = this.permutations[y + 1] + 0;
                    q = this.permutations[p] + db;
                    r = this.lerp(z, this.gradientDot(this.permutations[o], w, bb), this.gradientDot(this.permutations[q], w - 1.0, 0.0, bb));
                    s = this.lerp(
                        z, this.gradientDot(this.permutations[o + 1], w, 0.0, bb - 1.0), this.gradientDot(this.permutations[q + 1], w - 1.0, 0.0, bb - 1.0)
                    );
                    double fb = this.lerp(eb, r, s);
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
                double ub = d + tb * g + this.offsetX;
                int vb = (int)ub;
                if (ub < vb) {
                    vb--;
                }

                int wb = vb & 0xFF;
                ub -= vb;
                double xb = ub * ub * ub * (ub * (ub * 6.0 - 15.0) + 10.0);

                for (int yb = 0; yb < k; yb++) {
                    double zb = f + yb * l + this.offsetZ;
                    int ac = (int)zb;
                    if (zb < ac) {
                        ac--;
                    }

                    int bc = ac & 0xFF;
                    zb -= ac;
                    double cc = zb * zb * zb * (zb * (zb * 6.0 - 15.0) + 10.0);

                    for (int dc = 0; dc < j; dc++) {
                        double ec = e + dc * h + this.offsetY;
                        int fc = (int)ec;
                        if (ec < fc) {
                            fc--;
                        }

                        int gc = fc & 0xFF;
                        ec -= fc;
                        double hc = ec * ec * ec * (ec * (ec * 6.0 - 15.0) + 10.0);
                        if (dc == 0 || gc != ib) {
                            ib = gc;
                            jb = this.permutations[wb] + gc;
                            kb = this.permutations[jb] + bc;
                            lb = this.permutations[jb + 1] + bc;
                            mb = this.permutations[wb + 1] + gc;
                            nb = this.permutations[mb] + bc;
                            ob = this.permutations[mb + 1] + bc;
                            pb = this.lerp(xb, this.gradientDot(this.permutations[kb], ub, ec, zb), this.gradientDot(this.permutations[nb], ub - 1.0, ec, zb));
                            qb = this.lerp(
                                xb, this.gradientDot(this.permutations[lb], ub, ec - 1.0, zb), this.gradientDot(this.permutations[ob], ub - 1.0, ec - 1.0, zb)
                            );
                            rb = this.lerp(
                                xb,
                                this.gradientDot(this.permutations[kb + 1], ub, ec, zb - 1.0),
                                this.gradientDot(this.permutations[nb + 1], ub - 1.0, ec, zb - 1.0)
                            );
                            sb = this.lerp(
                                xb,
                                this.gradientDot(this.permutations[lb + 1], ub, ec - 1.0, zb - 1.0),
                                this.gradientDot(this.permutations[ob + 1], ub - 1.0, ec - 1.0, zb - 1.0)
                            );
                        }

                        double ic = this.lerp(hc, pb, qb);
                        double jc = this.lerp(hc, rb, sb);
                        double kc = this.lerp(cc, ic, jc);
                        ds[gb++] += kc * hb;
                    }
                }
            }
        }
    }
}

