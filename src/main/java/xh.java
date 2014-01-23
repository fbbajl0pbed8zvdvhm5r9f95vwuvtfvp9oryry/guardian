import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xh extends ru {
    private boolean a = true;
    private double b = 0.07;
    private int c;
    private double d;
    private double e;
    private double f;
    private double g;
    private double h;
    @Environment(EnvType.CLIENT)
    private double i;
    @Environment(EnvType.CLIENT)
    private double at;
    @Environment(EnvType.CLIENT)
    private double au;

    public xh(ahn var1) {
        super(var1);
        this.k = true;
        this.a(1.5F, 0.6F);
        this.L = this.N / 2.0F;
    }

    @Override
    protected boolean f_() {
        return false;
    }

    @Override
    protected void c() {
        this.af.a(17, new Integer(0));
        this.af.a(18, new Integer(1));
        this.af.a(19, new Float(0.0F));
    }

    @Override
    public bbd h(ru var1) {
        return var1.C;
    }

    @Override
    public bbd M() {
        return this.C;
    }

    @Override
    public boolean V() {
        return true;
    }

    public xh(ahn var1, double var2, double var4, double var6) {
        this(var1);
        this.b(var2, var4 + this.L, var6);
        this.v = 0.0;
        this.w = 0.0;
        this.x = 0.0;
        this.p = var2;
        this.q = var4;
        this.r = var6;
    }

    @Override
    public double af() {
        return this.N * 0.0 - 0.3F;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (!this.o.C && !this.K) {
            this.b(-this.g());
            this.a(10);
            this.a(this.e() + var2 * 10.0F);
            this.T();
            boolean var3 = var1.j() instanceof zh && ((zh)var1.j()).bE.d;
            if (var3 || this.e() > 40.0F) {
                if (this.l != null) {
                    this.l.a(this);
                }

                if (!var3) {
                    this.a(adp.az, 1, 0.0F);
                }

                this.E();
            }

            return true;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void ak() {
        this.b(-this.g());
        this.a(10);
        this.a(this.e() * 11.0F);
    }

    @Override
    public boolean U() {
        return !this.K;
    }

    @Override
    public void m_() {
        super.m_();
        if (this.f() > 0) {
            this.a(this.f() - 1);
        }

        if (this.e() > 0.0F) {
            this.a(this.e() - 1.0F);
        }

        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        byte var1 = 5;
        double var2 = 0.0;

        for (int var4 = 0; var4 < var1; var4++) {
            double var5 = this.C.b + (this.C.e - this.C.b) * (var4 + 0) / var1 - 0.125;
            double var7 = this.C.b + (this.C.e - this.C.b) * (var4 + 1) / var1 - 0.125;
            bbd var9 = new bbd(this.C.a, var5, this.C.c, this.C.d, var7, this.C.f);
            if (this.o.b(var9, ayc.h)) {
                var2 += 1.0 / var1;
            }
        }

        double var19 = Math.sqrt(this.v * this.v + this.x * this.x);
        if (var19 > 0.2975) {
            double var6 = Math.cos(this.y * Math.PI / 180.0);
            double var8 = Math.sin(this.y * Math.PI / 180.0);

            for (int var10 = 0; var10 < 1.0 + var19 * 60.0; var10++) {
                double var11 = this.Z.nextFloat() * 2.0F - 1.0F;
                double var13 = (this.Z.nextInt(2) * 2 - 1) * 0.7;
                if (this.Z.nextBoolean()) {
                    double var15 = this.s - var6 * var11 * 0.8 + var8 * var13;
                    double var17 = this.u - var8 * var11 * 0.8 - var6 * var13;
                    this.o.a("splash", var15, this.t - 0.125, var17, this.v, this.w, this.x);
                } else {
                    double var43 = this.s + var6 + var8 * var11 * 0.7;
                    double var44 = this.u + var8 - var6 * var11 * 0.7;
                    this.o.a("splash", var43, this.t - 0.125, var44, this.v, this.w, this.x);
                }
            }
        }

        if (this.o.C && this.a) {
            if (this.c > 0) {
                double var23 = this.s + (this.d - this.s) / this.c;
                double var31 = this.t + (this.e - this.t) / this.c;
                double var36 = this.u + (this.f - this.u) / this.c;
                double var40 = py.g(this.g - this.y);
                this.y = (float)(this.y + var40 / this.c);
                this.z = (float)(this.z + (this.h - this.z) / this.c);
                this.c--;
                this.b(var23, var31, var36);
                this.b(this.y, this.z);
            } else {
                double var24 = this.s + this.v;
                double var32 = this.t + this.w;
                double var37 = this.u + this.x;
                this.b(var24, var32, var37);
                if (this.D) {
                    this.v *= 0.5;
                    this.w *= 0.5;
                    this.x *= 0.5;
                }

                this.v *= 0.99F;
                this.w *= 0.95F;
                this.x *= 0.99F;
            }
        } else {
            if (var2 < 1.0) {
                double var20 = var2 * 2.0 - 1.0;
                this.w += 0.04F * var20;
            } else {
                if (this.w < 0.0) {
                    this.w /= 2.0;
                }

                this.w += 0.007F;
            }

            if (this.l != null && this.l instanceof sr) {
                sr var21 = (sr)this.l;
                float var25 = this.l.y + -var21.bd * 90.0F;
                this.v = this.v + -Math.sin(var25 * (float) Math.PI / 180.0F) * this.b * var21.be * 0.05F;
                this.x = this.x + Math.cos(var25 * (float) Math.PI / 180.0F) * this.b * var21.be * 0.05F;
            }

            double var22 = Math.sqrt(this.v * this.v + this.x * this.x);
            if (var22 > 0.35) {
                double var26 = 0.35 / var22;
                this.v *= var26;
                this.x *= var26;
                var22 = 0.35;
            }

            if (var22 > var19 && this.b < 0.35) {
                this.b = this.b + (0.35 - this.b) / 35.0;
                if (this.b > 0.35) {
                    this.b = 0.35;
                }
            } else {
                this.b = this.b - (this.b - 0.07) / 35.0;
                if (this.b < 0.07) {
                    this.b = 0.07;
                }
            }

            for (int var27 = 0; var27 < 4; var27++) {
                int var33 = py.c(this.s + (var27 % 2 - 0.5) * 0.8);
                int var34 = py.c(this.u + (var27 / 2 - 0.5) * 0.8);

                for (int var38 = 0; var38 < 2; var38++) {
                    int var12 = py.c(this.t) + var38;
                    cw var41 = new cw(var33, var12, var34);
                    aju var14 = this.o.c(var41);
                    if (var14 == ajz.aC) {
                        this.o.h(var41);
                        this.E = false;
                    } else if (var14 == ajz.bi) {
                        this.o.a(var41, true);
                        this.E = false;
                    }
                }
            }

            if (this.D) {
                this.v *= 0.5;
                this.w *= 0.5;
                this.x *= 0.5;
            }

            this.d(this.v, this.w, this.x);
            if (!this.E || !(var19 > 0.2)) {
                this.v *= 0.99F;
                this.w *= 0.95F;
                this.x *= 0.99F;
            } else if (!this.o.C && !this.K) {
                this.E();

                for (int var28 = 0; var28 < 3; var28++) {
                    this.a(adm.a(ajz.f), 1, 0.0F);
                }

                for (int var29 = 0; var29 < 2; var29++) {
                    this.a(adp.y, 1, 0.0F);
                }
            }

            this.z = 0.0F;
            double var30 = this.y;
            double var35 = this.p - this.s;
            double var39 = this.r - this.u;
            if (var35 * var35 + var39 * var39 > 0.001) {
                var30 = (float)(Math.atan2(var39, var35) * 180.0 / Math.PI);
            }

            double var42 = py.g(var30 - this.y);
            if (var42 > 20.0) {
                var42 = 20.0;
            }

            if (var42 < -20.0) {
                var42 = -20.0;
            }

            this.y = (float)(this.y + var42);
            this.b(this.y, this.z);
            if (!this.o.C) {
                List var16 = this.o.b(this, this.C.b(0.2F, 0.0, 0.2F));
                if (var16 != null && !var16.isEmpty()) {
                    for (int var45 = 0; var45 < var16.size(); var45++) {
                        ru var18 = (ru)var16.get(var45);
                        if (var18 != this.l && var18.V() && var18 instanceof xh) {
                            var18.g(this);
                        }
                    }
                }

                if (this.l != null && this.l.K) {
                    this.l = null;
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        if (this.a) {
            this.c = var9 + 5;
        } else {
            double var10 = var1 - this.s;
            double var12 = var3 - this.t;
            double var14 = var5 - this.u;
            double var16 = var10 * var10 + var12 * var12 + var14 * var14;
            if (!(var16 > 1.0)) {
                return;
            }

            this.c = 3;
        }

        this.d = var1;
        this.e = var3;
        this.f = var5;
        this.g = var7;
        this.h = var8;
        this.v = this.i;
        this.w = this.at;
        this.x = this.au;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void i(double var1, double var3, double var5) {
        this.i = this.v = var1;
        this.at = this.w = var3;
        this.au = this.x = var5;
    }

    @Override
    public void ad() {
        if (this.l != null) {
            double var1 = Math.cos(this.y * Math.PI / 180.0) * 0.4;
            double var3 = Math.sin(this.y * Math.PI / 180.0) * 0.4;
            this.l.b(this.s + var1, this.t + this.af() + this.l.ae(), this.u + var3);
        }
    }

    @Override
    protected void b(ea var1) {
    }

    @Override
    protected void a(ea var1) {
    }

    @Override
    public boolean c(zh var1) {
        if (this.l != null && this.l instanceof zh && this.l != var1) {
            return true;
        }

        if (!this.o.C) {
            var1.a(this);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    protected void a(double var1, boolean var3, aju var4, cw var5) {
        int var6 = py.c(this.s);
        int var7 = py.c(this.t);
        int var8 = py.c(this.u);
        if (var3) {
            if (this.R > 3.0F) {
                this.e(this.R, 1.0F);
                if (!this.o.C && !this.K) {
                    this.E();

                    for (int var9 = 0; var9 < 3; var9++) {
                        this.a(adm.a(ajz.f), 1, 0.0F);
                    }

                    for (int var10 = 0; var10 < 2; var10++) {
                        this.a(adp.y, 1, 0.0F);
                    }
                }

                this.R = 0.0F;
            }
        } else if (this.o.c(new cw(this).b()).o() != ayc.h && var1 < 0.0) {
            this.R = (float)(this.R - var1);
        }
    }

    public void a(float var1) {
        this.af.b(19, var1);
    }

    public float e() {
        return this.af.d(19);
    }

    public void a(int var1) {
        this.af.b(17, var1);
    }

    public int f() {
        return this.af.c(17);
    }

    public void b(int var1) {
        this.af.b(18, var1);
    }

    public int g() {
        return this.af.c(18);
    }

    @Environment(EnvType.CLIENT)
    public void a(boolean var1) {
        this.a = var1;
    }
}

