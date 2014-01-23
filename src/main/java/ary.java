import java.util.List;
import java.util.Random;

public class ary implements aqw {
    private final ahn h;
    private final Random i;
    private double[] j = new double[256];
    private double[] k = new double[256];
    private double[] l = new double[256];
    private double[] m;
    private final axt n;
    private final axt o;
    private final axt p;
    private final axt q;
    private final axt r;
    public final axt a;
    public final axt b;
    private final asu s = new asu();
    private final atb t = new atb();
    private final asv u = new asv();
    private final asr v = new ath(ajz.bY, 13, ajz.aL);
    private final asw w = new asw(ajz.k, true);
    private final asw x = new asw(ajz.k, false);
    private final ass y = new ass(ajz.P);
    private final ass z = new ass(ajz.Q);
    private final auj A = new auj();
    private final asa B = new asb();
    double[] c;
    double[] d;
    double[] e;
    double[] f;
    double[] g;

    public ary(ahn var1, long var2) {
        this.h = var1;
        this.i = new Random(var2);
        this.n = new axt(this.i, 16);
        this.o = new axt(this.i, 16);
        this.p = new axt(this.i, 8);
        this.q = new axt(this.i, 4);
        this.r = new axt(this.i, 4);
        this.a = new axt(this.i, 10);
        this.b = new axt(this.i, 16);
    }

    public void a(int var1, int var2, aju[] var3) {
        byte var4 = 4;
        byte var5 = 32;
        int var6 = var4 + 1;
        byte var7 = 17;
        int var8 = var4 + 1;
        this.m = this.a(this.m, var1 * var4, 0, var2 * var4, var6, var7, var8);

        for (int var9 = 0; var9 < var4; var9++) {
            for (int var10 = 0; var10 < var4; var10++) {
                for (int var11 = 0; var11 < 16; var11++) {
                    double var12 = 0.125;
                    double var14 = this.m[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var16 = this.m[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var18 = this.m[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 0];
                    double var20 = this.m[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 0];
                    double var22 = (this.m[((var9 + 0) * var8 + var10 + 0) * var7 + var11 + 1] - var14) * var12;
                    double var24 = (this.m[((var9 + 0) * var8 + var10 + 1) * var7 + var11 + 1] - var16) * var12;
                    double var26 = (this.m[((var9 + 1) * var8 + var10 + 0) * var7 + var11 + 1] - var18) * var12;
                    double var28 = (this.m[((var9 + 1) * var8 + var10 + 1) * var7 + var11 + 1] - var20) * var12;

                    for (int var30 = 0; var30 < 8; var30++) {
                        double var31 = 0.25;
                        double var33 = var14;
                        double var35 = var16;
                        double var37 = (var18 - var14) * var31;
                        double var39 = (var20 - var16) * var31;

                        for (int var41 = 0; var41 < 4; var41++) {
                            int var42 = var41 + var9 * 4 << 11 | 0 + var10 * 4 << 7 | var11 * 8 + var30;
                            short var43 = 128;
                            double var44 = 0.25;
                            double var46 = var33;
                            double var48 = (var35 - var33) * var44;

                            for (int var50 = 0; var50 < 4; var50++) {
                                aju var51 = null;
                                if (var11 * 8 + var30 < var5) {
                                    var51 = ajz.l;
                                }

                                if (var46 > 0.0) {
                                    var51 = ajz.aL;
                                }

                                var3[var42] = var51;
                                var42 += var43;
                                var46 += var48;
                            }

                            var33 += var37;
                            var35 += var39;
                        }

                        var14 += var22;
                        var16 += var24;
                        var18 += var26;
                        var20 += var28;
                    }
                }
            }
        }
    }

    public void b(int var1, int var2, aju[] var3) {
        byte var4 = 64;
        double var5 = 0.03125;
        this.j = this.q.a(this.j, var1 * 16, var2 * 16, 0, 16, 16, 1, var5, var5, 1.0);
        this.k = this.q.a(this.k, var1 * 16, 109, var2 * 16, 16, 1, 16, var5, 1.0, var5);
        this.l = this.r.a(this.l, var1 * 16, var2 * 16, 0, 16, 16, 1, var5 * 2.0, var5 * 2.0, var5 * 2.0);

        for (int var7 = 0; var7 < 16; var7++) {
            for (int var8 = 0; var8 < 16; var8++) {
                boolean var9 = this.j[var7 + var8 * 16] + this.i.nextDouble() * 0.2 > 0.0;
                boolean var10 = this.k[var7 + var8 * 16] + this.i.nextDouble() * 0.2 > 0.0;
                int var11 = (int)(this.l[var7 + var8 * 16] / 3.0 + 3.0 + this.i.nextDouble() * 0.25);
                int var12 = -1;
                aju var13 = ajz.aL;
                aju var14 = ajz.aL;

                for (int var15 = 127; var15 >= 0; var15--) {
                    int var16 = (var8 * 16 + var7) * 128 + var15;
                    if (var15 < 127 - this.i.nextInt(5) && var15 > this.i.nextInt(5)) {
                        aju var17 = var3[var16];
                        if (var17 == null || var17.o() == ayc.a) {
                            var12 = -1;
                        } else if (var17 == ajz.aL) {
                            if (var12 == -1) {
                                if (var11 <= 0) {
                                    var13 = null;
                                    var14 = ajz.aL;
                                } else if (var15 >= var4 - 4 && var15 <= var4 + 1) {
                                    var13 = ajz.aL;
                                    var14 = ajz.aL;
                                    if (var10) {
                                        var13 = ajz.n;
                                        var14 = ajz.aL;
                                    }

                                    if (var9) {
                                        var13 = ajz.aM;
                                        var14 = ajz.aM;
                                    }
                                }

                                if (var15 < var4 && (var13 == null || var13.o() == ayc.a)) {
                                    var13 = ajz.l;
                                }

                                var12 = var11;
                                if (var15 >= var4 - 1) {
                                    var3[var16] = var13;
                                } else {
                                    var3[var16] = var14;
                                }
                            } else if (var12 > 0) {
                                var12--;
                                var3[var16] = var14;
                            }
                        }
                    } else {
                        var3[var16] = ajz.h;
                    }
                }
            }
        }
    }

    @Override
    public aqz c(int var1, int var2) {
        return this.d(var1, var2);
    }

    @Override
    public aqz d(int var1, int var2) {
        this.i.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        aju[] var3 = new aju[32768];
        this.a(var1, var2, var3);
        this.b(var1, var2, var3);
        this.B.a(this, this.h, var1, var2, var3);
        this.A.a(this, this.h, var1, var2, var3);
        aqz var4 = new aqz(this.h, var3, var1, var2);
        aif[] var5 = this.h.v().b(null, var1 * 16, var2 * 16, 16, 16);
        byte[] var6 = var4.k();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)var5[var7].az;
        }

        var4.l();
        return var4;
    }

    private double[] a(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 2053.236;
        this.f = this.a.a(this.f, var2, var3, var4, var5, 1, var7, 1.0, 0.0, 1.0);
        this.g = this.b.a(this.g, var2, var3, var4, var5, 1, var7, 100.0, 0.0, 100.0);
        this.c = this.p.a(this.c, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 60.0, var8 / 80.0);
        this.d = this.n.a(this.d, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.e = this.o.a(this.e, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        int var12 = 0;
        double[] var13 = new double[var6];

        for (int var14 = 0; var14 < var6; var14++) {
            var13[var14] = Math.cos(var14 * Math.PI * 6.0 / var6) * 2.0;
            double var15 = var14;
            if (var14 > var6 / 2) {
                var15 = var6 - 1 - var14;
            }

            if (var15 < 4.0) {
                var15 = 4.0 - var15;
                var13[var14] -= var15 * var15 * var15 * 10.0;
            }
        }

        for (int var31 = 0; var31 < var5; var31++) {
            for (int var33 = 0; var33 < var7; var33++) {
                double var16 = 0.0;

                for (int var18 = 0; var18 < var6; var18++) {
                    double var19 = 0.0;
                    double var21 = var13[var18];
                    double var23 = this.d[var12] / 512.0;
                    double var25 = this.e[var12] / 512.0;
                    double var27 = (this.c[var12] / 10.0 + 1.0) / 2.0;
                    if (var27 < 0.0) {
                        var19 = var23;
                    } else if (var27 > 1.0) {
                        var19 = var25;
                    } else {
                        var19 = var23 + (var25 - var23) * var27;
                    }

                    var19 -= var21;
                    if (var18 > var6 - 4) {
                        double var29 = (var18 - (var6 - 4)) / 3.0F;
                        var19 = var19 * (1.0 - var29) + -10.0 * var29;
                    }

                    if (var18 < var16) {
                        double var36 = (var16 - var18) / 4.0;
                        if (var36 < 0.0) {
                            var36 = 0.0;
                        }

                        if (var36 > 1.0) {
                            var36 = 1.0;
                        }

                        var19 = var19 * (1.0 - var36) + -10.0 * var36;
                    }

                    var1[var12] = var19;
                    var12++;
                }
            }
        }

        return var1;
    }

    @Override
    public boolean a(int var1, int var2) {
        return true;
    }

    @Override
    public void a(aqw var1, int var2, int var3) {
        alo.M = true;
        cw var4 = new cw(var2 * 16, 0, var3 * 16);
        this.A.a(this.h, this.i, var2, var3);

        for (int var5 = 0; var5 < 8; var5++) {
            this.x.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(120) + 4, this.i.nextInt(16) + 8));
        }

        for (int var6 = 0; var6 < this.i.nextInt(this.i.nextInt(10) + 1) + 1; var6++) {
            this.s.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(120) + 4, this.i.nextInt(16) + 8));
        }

        for (int var7 = 0; var7 < this.i.nextInt(this.i.nextInt(10) + 1); var7++) {
            this.t.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(120) + 4, this.i.nextInt(16) + 8));
        }

        for (int var8 = 0; var8 < 10; var8++) {
            this.u.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(128), this.i.nextInt(16) + 8));
        }

        if (this.i.nextBoolean()) {
            this.y.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(128), this.i.nextInt(16) + 8));
        }

        if (this.i.nextBoolean()) {
            this.z.a(this.h, this.i, var4.a(this.i.nextInt(16) + 8, this.i.nextInt(128), this.i.nextInt(16) + 8));
        }

        for (int var9 = 0; var9 < 16; var9++) {
            this.v.a(this.h, this.i, var4.a(this.i.nextInt(16), this.i.nextInt(108) + 10, this.i.nextInt(16)));
        }

        for (int var10 = 0; var10 < 16; var10++) {
            this.w.a(this.h, this.i, var4.a(this.i.nextInt(16), this.i.nextInt(108) + 10, this.i.nextInt(16)));
        }

        alo.M = false;
    }

    @Override
    public boolean a(boolean var1, qb var2) {
        return true;
    }

    @Override
    public void c() {
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public boolean e() {
        return true;
    }

    @Override
    public String f() {
        return "HellRandomLevelSource";
    }

    @Override
    public List a(st var1, cw var2) {
        if (var1 == st.a) {
            if (this.A.b(var2)) {
                return this.A.b();
            }

            if (this.A.d(var2) && this.h.c(var2.b()) == ajz.bj) {
                return this.A.b();
            }
        }

        aif var3 = this.h.a(var2);
        return var3.a(var1);
    }

    @Override
    public cw a(ahn var1, String var2, cw var3) {
        return null;
    }

    @Override
    public int g() {
        return 0;
    }

    @Override
    public void e(int var1, int var2) {
        this.A.a(this, this.h, var1, var2, null);
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

