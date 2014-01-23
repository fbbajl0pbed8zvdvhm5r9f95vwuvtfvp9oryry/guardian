import java.util.Arrays;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xd extends ru {
    private static final List d = Arrays.asList(
        new xe(new ado(adp.T), 10).a(0.9F),
        new xe(new ado(adp.aA), 10),
        new xe(new ado(adp.aS), 10),
        new xe(new ado(adp.bn), 10),
        new xe(new ado(adp.F), 5),
        new xe(new ado(adp.aM), 2).a(0.9F),
        new xe(new ado(adp.z), 10),
        new xe(new ado(adp.y), 5),
        new xe(new ado(adp.aR, 10, 0), 1),
        new xe(new ado(ajz.bC), 10),
        new xe(new ado(adp.bh), 10)
    );
    private static final List e = Arrays.asList(
        new xe(new ado(ajz.bi), 1),
        new xe(new ado(adp.cb), 1),
        new xe(new ado(adp.av), 1),
        new xe(new ado(adp.f), 1).a(0.25F).a(),
        new xe(new ado(adp.aM), 1).a(0.25F).a(),
        new xe(new ado(adp.aG), 1).a()
    );
    private static final List f = Arrays.asList(
        new xe(new ado(adp.aP, 1, adf.a.a()), 60),
        new xe(new ado(adp.aP, 1, adf.b.a()), 25),
        new xe(new ado(adp.aP, 1, adf.c.a()), 2),
        new xe(new ado(adp.aP, 1, adf.d.a()), 13)
    );
    private int g = -1;
    private int h = -1;
    private int i = -1;
    private aju at;
    private boolean au;
    public int a;
    public zh b;
    private int av;
    private int aw;
    private int ax;
    private int ay;
    private int az;
    private float aA;
    public ru c;
    private int aB;
    private double aC;
    private double aD;
    private double aE;
    private double aF;
    private double aG;
    @Environment(EnvType.CLIENT)
    private double aH;
    @Environment(EnvType.CLIENT)
    private double aI;
    @Environment(EnvType.CLIENT)
    private double aJ;

    public xd(ahn var1) {
        super(var1);
        this.a(0.25F, 0.25F);
        this.ak = true;
    }

    @Environment(EnvType.CLIENT)
    public xd(ahn var1, double var2, double var4, double var6, zh var8) {
        this(var1);
        this.b(var2, var4, var6);
        this.ak = true;
        this.b = var8;
        var8.bK = this;
    }

    public xd(ahn var1, zh var2) {
        super(var1);
        this.ak = true;
        this.b = var2;
        this.b.bK = this;
        this.a(0.25F, 0.25F);
        this.b(var2.s, var2.t + 1.62 - var2.L, var2.u, var2.y, var2.z);
        this.s = this.s - py.b(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.t -= 0.1F;
        this.u = this.u - py.a(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.b(this.s, this.t, this.u);
        this.L = 0.0F;
        float var3 = 0.4F;
        this.v = -py.a(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var3;
        this.x = py.b(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var3;
        this.w = -py.a(this.z / 180.0F * (float) Math.PI) * var3;
        this.c(this.v, this.w, this.x, 1.5F, 1.0F);
    }

    @Override
    protected void c() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(double var1) {
        double var3 = this.C.a() * 4.0;
        var3 *= 64.0;
        return var1 < var3 * var3;
    }

    public void c(double var1, double var3, double var5, float var7, float var8) {
        float var9 = py.a(var1 * var1 + var3 * var3 + var5 * var5);
        var1 /= var9;
        var3 /= var9;
        var5 /= var9;
        var1 += this.Z.nextGaussian() * 0.0075F * var8;
        var3 += this.Z.nextGaussian() * 0.0075F * var8;
        var5 += this.Z.nextGaussian() * 0.0075F * var8;
        var1 *= var7;
        var3 *= var7;
        var5 *= var7;
        this.v = var1;
        this.w = var3;
        this.x = var5;
        float var10 = py.a(var1 * var1 + var5 * var5);
        this.A = this.y = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.B = this.z = (float)(Math.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.av = 0;
    }

    @Override
    public void m_() {
        super.m_();
        if (this.aB > 0) {
            double var29 = this.s + (this.aC - this.s) / this.aB;
            double var31 = this.t + (this.aD - this.t) / this.aB;
            double var32 = this.u + (this.aE - this.u) / this.aB;
            double var7 = py.g(this.aF - this.y);
            this.y = (float)(this.y + var7 / this.aB);
            this.z = (float)(this.z + (this.aG - this.z) / this.aB);
            this.aB--;
            this.b(var29, var31, var32);
            this.b(this.y, this.z);
        } else {
            if (!this.o.C) {
                ado var1 = this.b.bG();
                if (this.b.K || !this.b.aa() || var1 == null || var1.b() != adp.aM || this.f(this.b) > 1024.0) {
                    this.E();
                    this.b.bK = null;
                    return;
                }

                if (this.c != null) {
                    if (!this.c.K) {
                        this.s = this.c.s;
                        this.t = this.c.C.b + this.c.N * 0.8;
                        this.u = this.c.u;
                        return;
                    }

                    this.c = null;
                }
            }

            if (this.a > 0) {
                this.a--;
            }

            if (this.au) {
                if (this.o.c(new cw(this.g, this.h, this.i)) == this.at) {
                    this.av++;
                    if (this.av == 1200) {
                        this.E();
                    }

                    return;
                }

                this.au = false;
                this.v = this.v * (this.Z.nextFloat() * 0.2F);
                this.w = this.w * (this.Z.nextFloat() * 0.2F);
                this.x = this.x * (this.Z.nextFloat() * 0.2F);
                this.av = 0;
                this.aw = 0;
            } else {
                this.aw++;
            }

            bbg var27 = new bbg(this.s, this.t, this.u);
            bbg var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            bbe var3 = this.o.a(var27, var2);
            var27 = new bbg(this.s, this.t, this.u);
            var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            if (var3 != null) {
                var2 = new bbg(var3.c.a, var3.c.b, var3.c.c);
            }

            ru var4 = null;
            List var5 = this.o.b(this, this.C.a(this.v, this.w, this.x).b(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                ru var9 = (ru)var5.get(var8);
                if (var9.U() && (var9 != this.b || this.aw >= 5)) {
                    float var10 = 0.3F;
                    bbd var11 = var9.C.b(var10, var10, var10);
                    bbe var12 = var11.a(var27, var2);
                    if (var12 != null) {
                        double var13 = var27.f(var12.c);
                        if (var13 < var6 || var6 == 0.0) {
                            var4 = var9;
                            var6 = var13;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new bbe(var4);
            }

            if (var3 != null) {
                if (var3.d != null) {
                    if (var3.d.a(ri.a(this, this.b), 0.0F)) {
                        this.c = var3.d;
                    }
                } else {
                    this.au = true;
                }
            }

            if (!this.au) {
                this.d(this.v, this.w, this.x);
                float var33 = py.a(this.v * this.v + this.x * this.x);
                this.y = (float)(Math.atan2(this.v, this.x) * 180.0 / (float) Math.PI);
                this.z = (float)(Math.atan2(this.w, var33) * 180.0 / (float) Math.PI);

                while (this.z - this.B < -180.0F) {
                    this.B -= 360.0F;
                }

                while (this.z - this.B >= 180.0F) {
                    this.B += 360.0F;
                }

                while (this.y - this.A < -180.0F) {
                    this.A -= 360.0F;
                }

                while (this.y - this.A >= 180.0F) {
                    this.A += 360.0F;
                }

                this.z = this.B + (this.z - this.B) * 0.2F;
                this.y = this.A + (this.y - this.A) * 0.2F;
                float var34 = 0.92F;
                if (this.D || this.E) {
                    var34 = 0.5F;
                }

                byte var35 = 5;
                double var36 = 0.0;

                for (int var37 = 0; var37 < var35; var37++) {
                    double var14 = this.C.b + (this.C.e - this.C.b) * (var37 + 0) / var35 - 0.125 + 0.125;
                    double var16 = this.C.b + (this.C.e - this.C.b) * (var37 + 1) / var35 - 0.125 + 0.125;
                    bbd var18 = new bbd(this.C.a, var14, this.C.c, this.C.d, var16, this.C.f);
                    if (this.o.b(var18, ayc.h)) {
                        var36 += 1.0 / var35;
                    }
                }

                if (!this.o.C && var36 > 0.0) {
                    nm var38 = (nm)this.o;
                    int var40 = 1;
                    cw var15 = new cw(this).a();
                    if (this.Z.nextFloat() < 0.25F && this.o.B(var15)) {
                        var40 = 2;
                    }

                    if (this.Z.nextFloat() < 0.5F && !this.o.j(var15)) {
                        var40--;
                    }

                    if (this.ax > 0) {
                        this.ax--;
                        if (this.ax <= 0) {
                            this.ay = 0;
                            this.az = 0;
                        }
                    } else if (this.az > 0) {
                        this.az -= var40;
                        if (this.az <= 0) {
                            this.w -= 0.2F;
                            this.a("random.splash", (float)0.25F, 1.0F + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.4F);
                            float var41 = py.c(this.C.b);
                            var38.a("bubble", this.s, var41 + 1.0F, this.u, (int)(1.0F + this.M * 20.0F), this.M, 0.0, this.M, 0.2F);
                            var38.a("wake", this.s, var41 + 1.0F, this.u, (int)(1.0F + this.M * 20.0F), this.M, 0.0, this.M, 0.2F);
                            this.ax = py.a(this.Z, 10, 30);
                        } else {
                            this.aA = (float)(this.aA + this.Z.nextGaussian() * 4.0);
                            float var42 = this.aA * (float) (Math.PI / 180.0);
                            float var17 = py.a(var42);
                            float var45 = py.b(var42);
                            double var19 = this.s + var17 * this.az * 0.1F;
                            double var21 = py.c(this.C.b) + 1.0F;
                            double var23 = this.u + var45 * this.az * 0.1F;
                            if (this.Z.nextFloat() < 0.15F) {
                                var38.a("bubble", var19, var21 - 0.1F, var23, 1, var17, 0.1, var45, 0.0);
                            }

                            float var25 = var17 * 0.04F;
                            float var26 = var45 * 0.04F;
                            var38.a("wake", var19, var21, var23, 0, var26, 0.01, -var25, 1.0);
                            var38.a("wake", var19, var21, var23, 0, -var26, 0.01, var25, 1.0);
                        }
                    } else if (this.ay > 0) {
                        this.ay -= var40;
                        float var43 = 0.15F;
                        if (this.ay < 20) {
                            var43 = (float)(var43 + (20 - this.ay) * 0.05);
                        } else if (this.ay < 40) {
                            var43 = (float)(var43 + (40 - this.ay) * 0.02);
                        } else if (this.ay < 60) {
                            var43 = (float)(var43 + (60 - this.ay) * 0.01);
                        }

                        if (this.Z.nextFloat() < var43) {
                            float var44 = py.a(this.Z, 0.0F, 360.0F) * (float) (Math.PI / 180.0);
                            float var46 = py.a(this.Z, 25.0F, 60.0F);
                            double var47 = this.s + py.a(var44) * var46 * 0.1F;
                            double var48 = py.c(this.C.b) + 1.0F;
                            double var49 = this.u + py.b(var44) * var46 * 0.1F;
                            var38.a("splash", var47, var48, var49, 2 + this.Z.nextInt(2), 0.1F, 0.0, 0.1F, 0.0);
                        }

                        if (this.ay <= 0) {
                            this.aA = py.a(this.Z, 0.0F, 360.0F);
                            this.az = py.a(this.Z, 20, 80);
                        }
                    } else {
                        this.ay = py.a(this.Z, 100, 900);
                        this.ay = this.ay - agf.h(this.b) * 20 * 5;
                    }

                    if (this.ax > 0) {
                        this.w = this.w - this.Z.nextFloat() * this.Z.nextFloat() * this.Z.nextFloat() * 0.2;
                    }
                }

                double var39 = var36 * 2.0 - 1.0;
                this.w += 0.04F * var39;
                if (var36 > 0.0) {
                    var34 = (float)(var34 * 0.9);
                    this.w *= 0.8;
                }

                this.v *= var34;
                this.w *= var34;
                this.x *= var34;
                this.b(this.s, this.t, this.u);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.aC = var1;
        this.aD = var3;
        this.aE = var5;
        this.aF = var7;
        this.aG = var8;
        this.aB = var9;
        this.v = this.aH;
        this.w = this.aI;
        this.x = this.aJ;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void i(double var1, double var3, double var5) {
        this.aH = this.v = var1;
        this.aI = this.w = var3;
        this.aJ = this.x = var5;
    }

    @Override
    public void b(ea var1) {
        var1.a("xTile", (short)this.g);
        var1.a("yTile", (short)this.h);
        var1.a("zTile", (short)this.i);
        String var2 = aju.c.c(this.at);
        var1.a("inTile", var2 == null ? "" : var2);
        var1.a("shake", (byte)this.a);
        var1.a("inGround", (byte)(this.au ? 1 : 0));
    }

    @Override
    public void a(ea var1) {
        this.g = var1.e("xTile");
        this.h = var1.e("yTile");
        this.i = var1.e("zTile");
        if (var1.b("inTile", 8)) {
            this.at = aju.b(var1.j("inTile"));
        } else {
            this.at = aju.e(var1.d("inTile") & 255);
        }

        this.a = var1.d("shake") & 255;
        this.au = var1.d("inGround") == 1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    public int e() {
        if (this.o.C) {
            return 0;
        }

        byte var1 = 0;
        if (this.c != null) {
            double var2 = this.b.s - this.s;
            double var4 = this.b.t - this.t;
            double var6 = this.b.u - this.u;
            double var8 = py.a(var2 * var2 + var4 * var4 + var6 * var6);
            double var10 = 0.1;
            this.c.v += var2 * var10;
            this.c.w = this.c.w + (var4 * var10 + py.a(var8) * 0.08);
            this.c.x += var6 * var10;
            var1 = 3;
        } else if (this.ax > 0) {
            xj var13 = new xj(this.o, this.s, this.t, this.u, this.f());
            double var3 = this.b.s - this.s;
            double var5 = this.b.t - this.t;
            double var7 = this.b.u - this.u;
            double var9 = py.a(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 0.1;
            var13.v = var3 * var11;
            var13.w = var5 * var11 + py.a(var9) * 0.08;
            var13.x = var7 * var11;
            this.o.d(var13);
            this.b.o.d(new sm(this.b.o, this.b.s, this.b.t + 0.5, this.b.u + 0.5, this.Z.nextInt(6) + 1));
            var1 = 1;
        }

        if (this.au) {
            var1 = 2;
        }

        this.E();
        this.b.bK = null;
        return var1;
    }

    private ado f() {
        float var1 = this.o.r.nextFloat();
        int var2 = agf.g(this.b);
        int var3 = agf.h(this.b);
        float var4 = 0.1F - var2 * 0.025F - var3 * 0.01F;
        float var5 = 0.05F + var2 * 0.01F - var3 * 0.01F;
        var4 = py.a(var4, 0.0F, 1.0F);
        var5 = py.a(var5, 0.0F, 1.0F);
        if (var1 < var4) {
            this.b.a(pg.A, 1);
            return ((xe)qm.a(this.Z, d)).a(this.Z);
        } else {
            var1 -= var4;
            if (var1 < var5) {
                this.b.a(pg.B, 1);
                return ((xe)qm.a(this.Z, e)).a(this.Z);
            } else {
                var1 -= var5;
                this.b.a(pg.z, 1);
                return ((xe)qm.a(this.Z, f)).a(this.Z);
            }
        }
    }

    @Override
    public void E() {
        super.E();
        if (this.b != null) {
            this.b.bK = null;
        }
    }
}

