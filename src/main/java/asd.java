import java.util.List;
import java.util.Random;

public class asd implements aqw {
    private Random h;
    private axt i;
    private axt j;
    private axt k;
    public axt a;
    public axt b;
    private ahn l;
    private double[] m;
    private aif[] n;
    double[] c;
    double[] d;
    double[] e;
    double[] f;
    double[] g;

    public asd(ahn var1, long var2) {
        this.l = var1;
        this.h = new Random(var2);
        this.i = new axt(this.h, 16);
        this.j = new axt(this.h, 16);
        this.k = new axt(this.h, 8);
        this.a = new axt(this.h, 10);
        this.b = new axt(this.h, 16);
    }

    public void a(int var1, int var2, aju[] var3) {
        byte var4 = 2;
        int var5 = var4 + 1;
        byte var6 = 33;
        int var7 = var4 + 1;
        this.m = this.a(this.m, var1 * var4, 0, var2 * var4, var5, var6, var7);

        for (int var8 = 0; var8 < var4; var8++) {
            for (int var9 = 0; var9 < var4; var9++) {
                for (int var10 = 0; var10 < 32; var10++) {
                    double var11 = 0.25;
                    double var13 = this.m[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var15 = this.m[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var17 = this.m[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 0];
                    double var19 = this.m[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 0];
                    double var21 = (this.m[((var8 + 0) * var7 + var9 + 0) * var6 + var10 + 1] - var13) * var11;
                    double var23 = (this.m[((var8 + 0) * var7 + var9 + 1) * var6 + var10 + 1] - var15) * var11;
                    double var25 = (this.m[((var8 + 1) * var7 + var9 + 0) * var6 + var10 + 1] - var17) * var11;
                    double var27 = (this.m[((var8 + 1) * var7 + var9 + 1) * var6 + var10 + 1] - var19) * var11;

                    for (int var29 = 0; var29 < 4; var29++) {
                        double var30 = 0.125;
                        double var32 = var13;
                        double var34 = var15;
                        double var36 = (var17 - var13) * var30;
                        double var38 = (var19 - var15) * var30;

                        for (int var40 = 0; var40 < 8; var40++) {
                            int var41 = var40 + var8 * 8 << 11 | var9 * 8 << 7 | var10 * 4 + var29;
                            short var42 = 128;
                            double var43 = 0.125;
                            double var45 = var32;
                            double var47 = (var34 - var32) * var43;

                            for (int var49 = 0; var49 < 8; var49++) {
                                aju var50 = null;
                                if (var45 > 0.0) {
                                    var50 = ajz.bs;
                                }

                                var3[var41] = var50;
                                var41 += var42;
                                var45 += var47;
                            }

                            var32 += var36;
                            var34 += var38;
                        }

                        var13 += var21;
                        var15 += var23;
                        var17 += var25;
                        var19 += var27;
                    }
                }
            }
        }
    }

    public void a(aju[] var1) {
        for (int var2 = 0; var2 < 16; var2++) {
            for (int var3 = 0; var3 < 16; var3++) {
                byte var4 = 1;
                int var5 = -1;
                aju var6 = ajz.bs;
                aju var7 = ajz.bs;

                for (int var8 = 127; var8 >= 0; var8--) {
                    int var9 = (var3 * 16 + var2) * 128 + var8;
                    aju var10 = var1[var9];
                    if (var10 == null || var10.o() == ayc.a) {
                        var5 = -1;
                    } else if (var10 == ajz.b) {
                        if (var5 == -1) {
                            if (var4 <= 0) {
                                var6 = null;
                                var7 = ajz.bs;
                            }

                            var5 = var4;
                            if (var8 >= 0) {
                                var1[var9] = var6;
                            } else {
                                var1[var9] = var7;
                            }
                        } else if (var5 > 0) {
                            var5--;
                            var1[var9] = var7;
                        }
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
        this.h.setSeed(var1 * 341873128712L + var2 * 132897987541L);
        aju[] var3 = new aju[32768];
        this.n = this.l.v().b(this.n, var1 * 16, var2 * 16, 16, 16);
        this.a(var1, var2, var3);
        this.a(var3);
        aqz var4 = new aqz(this.l, var3, var1, var2);
        byte[] var5 = var4.k();

        for (int var6 = 0; var6 < var5.length; var6++) {
            var5[var6] = (byte)this.n[var6].az;
        }

        var4.b();
        return var4;
    }

    private double[] a(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        }

        double var8 = 684.412;
        double var10 = 684.412;
        this.f = this.a.a(this.f, var2, var4, var5, var7, 1.121, 1.121, 0.5);
        this.g = this.b.a(this.g, var2, var4, var5, var7, 200.0, 200.0, 0.5);
        var8 *= 2.0;
        this.c = this.k.a(this.c, var2, var3, var4, var5, var6, var7, var8 / 80.0, var10 / 160.0, var8 / 80.0);
        this.d = this.i.a(this.d, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        this.e = this.j.a(this.e, var2, var3, var4, var5, var6, var7, var8, var10, var8);
        int var12 = 0;

        for (int var13 = 0; var13 < var5; var13++) {
            for (int var14 = 0; var14 < var7; var14++) {
                float var15 = (var13 + var2) / 1.0F;
                float var16 = (var14 + var4) / 1.0F;
                float var17 = 100.0F - py.c(var15 * var15 + var16 * var16) * 8.0F;
                if (var17 > 80.0F) {
                    var17 = 80.0F;
                }

                if (var17 < -100.0F) {
                    var17 = -100.0F;
                }

                for (int var18 = 0; var18 < var6; var18++) {
                    double var19 = 0.0;
                    double var21 = this.d[var12] / 512.0;
                    double var23 = this.e[var12] / 512.0;
                    double var25 = (this.c[var12] / 10.0 + 1.0) / 2.0;
                    if (var25 < 0.0) {
                        var19 = var21;
                    } else if (var25 > 1.0) {
                        var19 = var23;
                    } else {
                        var19 = var21 + (var23 - var21) * var25;
                    }

                    var19 -= 8.0;
                    var19 += var17;
                    byte var27 = 2;
                    if (var18 > var6 / 2 - var27) {
                        double var28 = (var18 - (var6 / 2 - var27)) / 64.0F;
                        if (var28 < 0.0) {
                            var28 = 0.0;
                        }

                        if (var28 > 1.0) {
                            var28 = 1.0;
                        }

                        var19 = var19 * (1.0 - var28) + -3000.0 * var28;
                    }

                    var27 = 8;
                    if (var18 < var27) {
                        double var35 = (var27 - var18) / (var27 - 1.0F);
                        var19 = var19 * (1.0 - var35) + -30.0 * var35;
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
        this.l.a(var4.a(16, 0, 16)).a(this.l, this.l.r, var4);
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
        return "RandomLevelSource";
    }

    @Override
    public List a(st var1, cw var2) {
        return this.l.a(var2).a(var1);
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
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

