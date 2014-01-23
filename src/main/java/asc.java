import java.util.List;
import java.util.Random;

public class asc implements aqw {
    private Random h;
    private axt i;
    private axt j;
    private axt k;
    private axu l;
    public axt a;
    public axt b;
    public axt c;
    private ahn m;
    private final boolean n;
    private ahx o;
    private final double[] p;
    private final float[] q;
    private double[] r = new double[256];
    private asa s = new arz();
    private avo t = new avo();
    private awv u = new awv();
    private aub v = new aub();
    private avf w = new avf();
    private asa x = new arv();
    private aif[] y;
    double[] d;
    double[] e;
    double[] f;
    double[] g;

    public asc(ahn var1, long var2, boolean var4) {
        this.m = var1;
        this.n = var4;
        this.o = var1.O().u();
        this.h = new Random(var2);
        this.i = new axt(this.h, 16);
        this.j = new axt(this.h, 16);
        this.k = new axt(this.h, 8);
        this.l = new axu(this.h, 4);
        this.a = new axt(this.h, 10);
        this.b = new axt(this.h, 16);
        this.c = new axt(this.h, 8);
        this.p = new double[825];
        this.q = new float[25];

        for (int var5 = -2; var5 <= 2; var5++) {
            for (int var6 = -2; var6 <= 2; var6++) {
                float var7 = 10.0F / py.c(var5 * var5 + var6 * var6 + 0.2F);
                this.q[var5 + 2 + (var6 + 2) * 5] = var7;
            }
        }
    }

    public void a(int var1, int var2, aju[] var3) {
        byte var4 = 63;
        this.y = this.m.v().a(this.y, var1 * 4 - 2, var2 * 4 - 2, 10, 10);
        this.a(var1 * 4, 0, var2 * 4);

        for (int var5 = 0; var5 < 4; var5++) {
            int var6 = var5 * 5;
            int var7 = (var5 + 1) * 5;

            for (int var8 = 0; var8 < 4; var8++) {
                int var9 = (var6 + var8) * 33;
                int var10 = (var6 + var8 + 1) * 33;
                int var11 = (var7 + var8) * 33;
                int var12 = (var7 + var8 + 1) * 33;

                for (int var13 = 0; var13 < 32; var13++) {
                    double var14 = 0.125;
                    double var16 = this.p[var9 + var13];
                    double var18 = this.p[var10 + var13];
                    double var20 = this.p[var11 + var13];
                    double var22 = this.p[var12 + var13];
                    double var24 = (this.p[var9 + var13 + 1] - var16) * var14;
                    double var26 = (this.p[var10 + var13 + 1] - var18) * var14;
                    double var28 = (this.p[var11 + var13 + 1] - var20) * var14;
                    double var30 = (this.p[var12 + var13 + 1] - var22) * var14;

                    for (int var32 = 0; var32 < 8; var32++) {
                        double var33 = 0.25;
                        double var35 = var16;
                        double var37 = var18;
                        double var39 = (var20 - var16) * var33;
                        double var41 = (var22 - var18) * var33;

                        for (int var43 = 0; var43 < 4; var43++) {
                            int var44 = var43 + var5 * 4 << 12 | 0 + var8 * 4 << 8 | var13 * 8 + var32;
                            short var45 = 256;
                            var44 -= var45;
                            double var46 = 0.25;
                            double var48 = var35;
                            double var50 = (var37 - var35) * var46;
                            var48 -= var50;

                            for (int var52 = 0; var52 < 4; var52++) {
                                if ((var48 += var50) > 0.0) {
                                    var3[var44 += var45] = ajz.b;
                                } else if (var13 * 8 + var32 < var4) {
                                    var3[var44 += var45] = ajz.j;
                                } else {
                                    var3[var44 += var45] = null;
                                }
                            }

                            var35 += var39;
                            var37 += var41;
                        }

                        var16 += var24;
                        var18 += var26;
                        var20 += var28;
                        var22 += var30;
                    }
                }
            }
        }
    }

    public void a(int var1, int var2, aju[] var3, byte[] var4, aif[] var5) {
        double var6 = 0.03125;
        this.r = this.l.a(this.r, var1 * 16, var2 * 16, 16, 16, var6 * 2.0, var6 * 2.0, 1.0);

        for (int var8 = 0; var8 < 16; var8++) {
            for (int var9 = 0; var9 < 16; var9++) {
                aif var10 = var5[var9 + var8 * 16];
                var10.a(this.m, this.h, var3, var4, var1 * 16 + var8, var2 * 16 + var9, this.r[var9 + var8 * 16]);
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
        aju[] var3 = new aju[65536];
        byte[] var4 = new byte[65536];
        this.a(var1, var2, var3);
        this.y = this.m.v().b(this.y, var1 * 16, var2 * 16, 16, 16);
        this.a(var1, var2, var3, var4, this.y);
        this.s.a(this, this.m, var1, var2, var3);
        this.x.a(this, this.m, var1, var2, var3);
        if (this.n) {
            this.v.a(this, this.m, var1, var2, var3);
            this.u.a(this, this.m, var1, var2, var3);
            this.t.a(this, this.m, var1, var2, var3);
            this.w.a(this, this.m, var1, var2, var3);
        }

        aqz var5 = new aqz(this.m, var3, var4, var1, var2);
        byte[] var6 = var5.k();

        for (int var7 = 0; var7 < var6.length; var7++) {
            var6[var7] = (byte)this.y[var7].az;
        }

        var5.b();
        return var5;
    }

    private void a(int var1, int var2, int var3) {
        double var4 = 684.412;
        double var6 = 684.412;
        double var8 = 512.0;
        double var10 = 512.0;
        this.g = this.b.a(this.g, var1, var3, 5, 5, 200.0, 200.0, 0.5);
        this.d = this.k.a(this.d, var1, var2, var3, 5, 33, 5, 8.555150000000001, 4.277575000000001, 8.555150000000001);
        this.e = this.i.a(this.e, var1, var2, var3, 5, 33, 5, 684.412, 684.412, 684.412);
        this.f = this.j.a(this.f, var1, var2, var3, 5, 33, 5, 684.412, 684.412, 684.412);
        boolean var45 = false;
        boolean var44 = false;
        int var12 = 0;
        int var13 = 0;
        double var14 = 8.5;

        for (int var16 = 0; var16 < 5; var16++) {
            for (int var17 = 0; var17 < 5; var17++) {
                float var18 = 0.0F;
                float var19 = 0.0F;
                float var20 = 0.0F;
                byte var21 = 2;
                aif var22 = this.y[var16 + 2 + (var17 + 2) * 10];

                for (int var23 = -var21; var23 <= var21; var23++) {
                    for (int var24 = -var21; var24 <= var21; var24++) {
                        aif var25 = this.y[var16 + var23 + 2 + (var17 + var24 + 2) * 10];
                        float var26 = var25.an;
                        float var27 = var25.ao;
                        if (this.o == ahx.e && var26 > 0.0F) {
                            var26 = 1.0F + var26 * 2.0F;
                            var27 = 1.0F + var27 * 4.0F;
                        }

                        float var28 = this.q[var23 + 2 + (var24 + 2) * 5] / (var26 + 2.0F);
                        if (var25.an > var22.an) {
                            var28 /= 2.0F;
                        }

                        var18 += var27 * var28;
                        var19 += var26 * var28;
                        var20 += var28;
                    }
                }

                var18 /= var20;
                var19 /= var20;
                var18 = var18 * 0.9F + 0.1F;
                var19 = (var19 * 4.0F - 1.0F) / 8.0F;
                double var50 = this.g[var13] / 8000.0;
                if (var50 < 0.0) {
                    var50 = -var50 * 0.3;
                }

                var50 = var50 * 3.0 - 2.0;
                if (var50 < 0.0) {
                    var50 /= 2.0;
                    if (var50 < -1.0) {
                        var50 = -1.0;
                    }

                    var50 /= 1.4;
                    var50 /= 2.0;
                } else {
                    if (var50 > 1.0) {
                        var50 = 1.0;
                    }

                    var50 /= 8.0;
                }

                var13++;
                double var55 = var19;
                double var58 = var18;
                var55 += var50 * 0.2;
                var55 = var55 * 8.5 / 8.0;
                double var29 = 8.5 + var55 * 4.0;

                for (int var31 = 0; var31 < 33; var31++) {
                    double var32 = (var31 - var29) * 12.0 * 128.0 / 256.0 / var58;
                    if (var32 < 0.0) {
                        var32 *= 4.0;
                    }

                    double var34 = this.e[var12] / 512.0;
                    double var36 = this.f[var12] / 512.0;
                    double var38 = (this.d[var12] / 10.0 + 1.0) / 2.0;
                    double var40 = py.b(var34, var36, var38) - var32;
                    if (var31 > 29) {
                        double var42 = (var31 - 29) / 3.0F;
                        var40 = var40 * (1.0 - var42) + -10.0 * var42;
                    }

                    this.p[var12] = var40;
                    var12++;
                }
            }
        }
    }

    @Override
    public boolean a(int var1, int var2) {
        return true;
    }

    @Override
    public void a(aqw var1, int var2, int var3) {
        alo.M = true;
        int var4 = var2 * 16;
        int var5 = var3 * 16;
        cw var6 = new cw(var4, 0, var5);
        aif var7 = this.m.a(var6.a(16, 0, 16));
        this.h.setSeed(this.m.I());
        long var8 = this.h.nextLong() / 2L * 2L + 1L;
        long var10 = this.h.nextLong() / 2L * 2L + 1L;
        this.h.setSeed(var2 * var8 + var3 * var10 ^ this.m.I());
        boolean var12 = false;
        if (this.n) {
            this.v.a(this.m, this.h, var2, var3);
            var12 = this.u.a(this.m, this.h, var2, var3);
            this.t.a(this.m, this.h, var2, var3);
            this.w.a(this.m, this.h, var2, var3);
        }

        if (var7 != aif.q && var7 != aif.F && !var12 && this.h.nextInt(4) == 0) {
            int var13 = this.h.nextInt(16) + 8;
            int var14 = this.h.nextInt(256);
            int var15 = this.h.nextInt(16) + 8;
            new ata(ajz.j).a(this.m, this.h, var6.a(var13, var14, var15));
        }

        if (!var12 && this.h.nextInt(8) == 0) {
            int var18 = this.h.nextInt(16) + 8;
            int var21 = this.h.nextInt(this.h.nextInt(248) + 8);
            int var24 = this.h.nextInt(16) + 8;
            if (var21 < 63 || this.h.nextInt(10) == 0) {
                new ata(ajz.l).a(this.m, this.h, var6.a(var18, var21, var24));
            }
        }

        for (int var19 = 0; var19 < 8; var19++) {
            int var22 = this.h.nextInt(16) + 8;
            int var25 = this.h.nextInt(256);
            int var16 = this.h.nextInt(16) + 8;
            new atg().a(this.m, this.h, var6.a(var22, var25, var16));
        }

        var7.a(this.m, this.h, new cw(var4, 0, var5));
        ahz.a(this.m, var7, var4 + 8, var5 + 8, 16, 16, this.h);
        var6 = var6.a(8, 0, 8);

        for (int var20 = 0; var20 < 16; var20++) {
            for (int var23 = 0; var23 < 16; var23++) {
                cw var26 = this.m.p(var6.a(var20, 0, var23));
                cw var27 = var26.b();
                if (this.m.u(var27)) {
                    this.m.d(var27, ajz.aD, 0, 2);
                }

                if (this.m.e(var26, true)) {
                    this.m.d(var26, ajz.aC, 0, 2);
                }
            }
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
        return "RandomLevelSource";
    }

    @Override
    public List a(st var1, cw var2) {
        aif var3 = this.m.a(var2);
        return var1 == st.a && this.w.a(var2) ? this.w.b() : var3.a(var1);
    }

    @Override
    public cw a(ahn var1, String var2, cw var3) {
        return "Stronghold".equals(var2) && this.t != null ? this.t.a(var1, var3) : null;
    }

    @Override
    public int g() {
        return 0;
    }

    @Override
    public void e(int var1, int var2) {
        if (this.n) {
            this.v.a(this, this.m, var1, var2, null);
            this.u.a(this, this.m, var1, var2, null);
            this.t.a(this, this.m, var1, var2, null);
            this.w.a(this, this.m, var1, var2, null);
        }
    }

    @Override
    public aqz a(cw var1) {
        return this.d(var1.n() >> 4, var1.p() >> 4);
    }
}

