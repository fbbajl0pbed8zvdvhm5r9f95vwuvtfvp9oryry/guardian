import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public abstract class xk extends ru implements ra {
    private boolean a;
    private String b;
    private static final int[][][] c = new int[][][]{
        {{0, 0, -1}, {0, 0, 1}},
        {{-1, 0, 0}, {1, 0, 0}},
        {{-1, -1, 0}, {1, 0, 0}},
        {{-1, 0, 0}, {1, -1, 0}},
        {{0, 0, -1}, {0, -1, 1}},
        {{0, -1, -1}, {0, 0, 1}},
        {{0, 0, 1}, {1, 0, 0}},
        {{0, 0, 1}, {-1, 0, 0}},
        {{0, 0, -1}, {-1, 0, 0}},
        {{0, 0, -1}, {1, 0, 0}}
    };
    private int d;
    private double e;
    private double f;
    private double g;
    private double h;
    private double i;
    @Environment(EnvType.CLIENT)
    private double at;
    @Environment(EnvType.CLIENT)
    private double au;
    @Environment(EnvType.CLIENT)
    private double av;

    public xk(ahn var1) {
        super(var1);
        this.k = true;
        this.a(0.98F, 0.7F);
        this.L = this.N / 2.0F;
    }

    public static xk a(ahn var0, double var1, double var3, double var5, xm var7) {
        switch (var7) {
            case b:
                return new xn(var0, var1, var3, var5);
            case c:
                return new xr(var0, var1, var3, var5);
            case d:
                return new xw(var0, var1, var3, var5);
            case e:
                return new xu(var0, var1, var3, var5);
            case f:
                return new xs(var0, var1, var3, var5);
            case g:
                return new xo(var0, var1, var3, var5);
            default:
                return new xt(var0, var1, var3, var5);
        }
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
        this.af.a(20, new Integer(0));
        this.af.a(21, new Integer(6));
        this.af.a(22, Byte.valueOf((byte)0));
    }

    @Override
    public bbd h(ru var1) {
        return var1.V() ? var1.C : null;
    }

    @Override
    public bbd M() {
        return null;
    }

    @Override
    public boolean V() {
        return true;
    }

    public xk(ahn var1, double var2, double var4, double var6) {
        this(var1);
        this.b(var2, var4, var6);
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
        if (this.o.C || this.K) {
            return true;
        }

        if (this.b(var1)) {
            return false;
        }

        this.k(-this.q());
        this.j(10);
        this.T();
        this.a(this.o() + var2 * 10.0F);
        boolean var3 = var1.j() instanceof zh && ((zh)var1.j()).bE.d;
        if (var3 || this.o() > 40.0F) {
            if (this.l != null) {
                this.l.a(this);
            }

            if (var3 && !this.d()) {
                this.E();
            } else {
                this.a(var1);
            }
        }

        return true;
    }

    public void a(ri var1) {
        this.E();
        ado var2 = new ado(adp.au, 1);
        if (this.b != null) {
            var2.c(this.b);
        }

        this.a(var2, 0.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void ak() {
        this.k(-this.q());
        this.j(10);
        this.a(this.o() + this.o() * 10.0F);
    }

    @Override
    public boolean U() {
        return !this.K;
    }

    @Override
    public void E() {
        super.E();
    }

    @Override
    public void m_() {
        if (this.p() > 0) {
            this.j(this.p() - 1);
        }

        if (this.o() > 0.0F) {
            this.a(this.o() - 1.0F);
        }

        if (this.t < -64.0) {
            this.J();
        }

        if (!this.o.C && this.o instanceof nm) {
            this.o.A.a("portal");
            MinecraftServer var1 = ((nm)this.o).r();
            int var2 = this.G();
            if (this.an) {
                if (var1.w()) {
                    if (this.m == null && this.ao++ >= var2) {
                        this.ao = var2;
                        this.am = this.aj();
                        byte var3;
                        if (this.o.s.r() == -1) {
                            var3 = 0;
                        } else {
                            var3 = -1;
                        }

                        this.c(var3);
                    }

                    this.an = false;
                }
            } else {
                if (this.ao > 0) {
                    this.ao -= 4;
                }

                if (this.ao < 0) {
                    this.ao = 0;
                }
            }

            if (this.am > 0) {
                this.am--;
            }

            this.o.A.b();
        }

        if (this.o.C) {
            if (this.d > 0) {
                double var19 = this.s + (this.e - this.s) / this.d;
                double var22 = this.t + (this.f - this.t) / this.d;
                double var5 = this.u + (this.g - this.u) / this.d;
                double var7 = py.g(this.h - this.y);
                this.y = (float)(this.y + var7 / this.d);
                this.z = (float)(this.z + (this.i - this.z) / this.d);
                this.d--;
                this.b(var19, var22, var5);
                this.b(this.y, this.z);
            } else {
                this.b(this.s, this.t, this.u);
                this.b(this.y, this.z);
            }
        } else {
            this.p = this.s;
            this.q = this.t;
            this.r = this.u;
            this.w -= 0.04F;
            int var18 = py.c(this.s);
            int var20 = py.c(this.t);
            int var21 = py.c(this.u);
            if (ajq.c_(this.o, new cw(var18, var20 - 1, var21))) {
                var20--;
            }

            double var4 = 0.4;
            double var6 = 0.0078125;
            aju var8 = this.o.c(new cw(var18, var20, var21));
            if (ajq.a(var8)) {
                int var9 = this.o.g(new cw(var18, var20, var21));
                this.a(var18, var20, var21, var4, var6, var8, var9);
                if (var8 == ajz.cc) {
                    this.a(var18, var20, var21, (var9 & 8) != 0);
                }
            } else {
                this.b(var4);
            }

            this.L();
            this.z = 0.0F;
            double var23 = this.p - this.s;
            double var11 = this.r - this.u;
            if (var23 * var23 + var11 * var11 > 0.001) {
                this.y = (float)(Math.atan2(var11, var23) * 180.0 / Math.PI);
                if (this.a) {
                    this.y += 180.0F;
                }
            }

            double var13 = py.g(this.y - this.A);
            if (var13 < -170.0 || var13 >= 170.0) {
                this.y += 180.0F;
                this.a = !this.a;
            }

            this.b(this.y, this.z);
            List var15 = this.o.b(this, this.C.b(0.2F, 0.0, 0.2F));
            if (var15 != null && !var15.isEmpty()) {
                for (int var16 = 0; var16 < var15.size(); var16++) {
                    ru var17 = (ru)var15.get(var16);
                    if (var17 != this.l && var17.V() && var17 instanceof xk) {
                        var17.g(this);
                    }
                }
            }

            if (this.l != null && this.l.K) {
                if (this.l.m == this) {
                    this.l.m = null;
                }

                this.l = null;
            }
        }
    }

    public void a(int var1, int var2, int var3, boolean var4) {
    }

    protected void b(double var1) {
        if (this.v < -var1) {
            this.v = -var1;
        }

        if (this.v > var1) {
            this.v = var1;
        }

        if (this.x < -var1) {
            this.x = -var1;
        }

        if (this.x > var1) {
            this.x = var1;
        }

        if (this.D) {
            this.v *= 0.5;
            this.w *= 0.5;
            this.x *= 0.5;
        }

        this.d(this.v, this.w, this.x);
        if (!this.D) {
            this.v *= 0.95F;
            this.w *= 0.95F;
            this.x *= 0.95F;
        }
    }

    protected void a(int var1, int var2, int var3, double var4, double var6, aju var8, int var9) {
        this.R = 0.0F;
        bbg var10 = this.a(this.s, this.t, this.u);
        this.t = var2;
        boolean var11 = false;
        boolean var12 = false;
        if (var8 == ajz.D) {
            var11 = (var9 & 8) != 0;
            var12 = !var11;
        }

        if (((ajq)var8).h()) {
            var9 &= 7;
        }

        if (var9 >= 2 && var9 <= 5) {
            this.t = var2 + 1;
        }

        if (var9 == 2) {
            this.v -= var6;
        }

        if (var9 == 3) {
            this.v += var6;
        }

        if (var9 == 4) {
            this.x += var6;
        }

        if (var9 == 5) {
            this.x -= var6;
        }

        int[][] var13 = c[var9];
        double var14 = var13[1][0] - var13[0][0];
        double var16 = var13[1][2] - var13[0][2];
        double var18 = Math.sqrt(var14 * var14 + var16 * var16);
        double var20 = this.v * var14 + this.x * var16;
        if (var20 < 0.0) {
            var14 = -var14;
            var16 = -var16;
        }

        double var22 = Math.sqrt(this.v * this.v + this.x * this.x);
        if (var22 > 2.0) {
            var22 = 2.0;
        }

        this.v = var22 * var14 / var18;
        this.x = var22 * var16 / var18;
        if (this.l != null && this.l instanceof sr) {
            double var24 = ((sr)this.l).be;
            if (var24 > 0.0) {
                double var26 = -Math.sin(this.l.y * (float) Math.PI / 180.0F);
                double var28 = Math.cos(this.l.y * (float) Math.PI / 180.0F);
                double var30 = this.v * this.v + this.x * this.x;
                if (var30 < 0.01) {
                    this.v += var26 * 0.1;
                    this.x += var28 * 0.1;
                    var12 = false;
                }
            }
        }

        if (var12) {
            double var49 = Math.sqrt(this.v * this.v + this.x * this.x);
            if (var49 < 0.03) {
                this.v *= 0.0;
                this.w *= 0.0;
                this.x *= 0.0;
            } else {
                this.v *= 0.5;
                this.w *= 0.0;
                this.x *= 0.5;
            }
        }

        double var50 = 0.0;
        double var52 = var1 + 0.5 + var13[0][0] * 0.5;
        double var53 = var3 + 0.5 + var13[0][2] * 0.5;
        double var54 = var1 + 0.5 + var13[1][0] * 0.5;
        double var32 = var3 + 0.5 + var13[1][2] * 0.5;
        var14 = var54 - var52;
        var16 = var32 - var53;
        if (var14 == 0.0) {
            this.s = var1 + 0.5;
            var50 = this.u - var3;
        } else if (var16 == 0.0) {
            this.u = var3 + 0.5;
            var50 = this.s - var1;
        } else {
            double var34 = this.s - var52;
            double var36 = this.u - var53;
            var50 = (var34 * var14 + var36 * var16) * 2.0;
        }

        this.s = var52 + var14 * var50;
        this.u = var53 + var16 * var50;
        this.b(this.s, this.t + this.L, this.u);
        double var55 = this.v;
        double var56 = this.x;
        if (this.l != null) {
            var55 *= 0.75;
            var56 *= 0.75;
        }

        if (var55 < -var4) {
            var55 = -var4;
        }

        if (var55 > var4) {
            var55 = var4;
        }

        if (var56 < -var4) {
            var56 = -var4;
        }

        if (var56 > var4) {
            var56 = var4;
        }

        this.d(var55, 0.0, var56);
        if (var13[0][1] != 0 && py.c(this.s) - var1 == var13[0][0] && py.c(this.u) - var3 == var13[0][2]) {
            this.b(this.s, this.t + var13[0][1], this.u);
        } else if (var13[1][1] != 0 && py.c(this.s) - var1 == var13[1][0] && py.c(this.u) - var3 == var13[1][2]) {
            this.b(this.s, this.t + var13[1][1], this.u);
        }

        this.n();
        bbg var38 = this.a(this.s, this.t, this.u);
        if (var38 != null && var10 != null) {
            double var39 = (var10.b - var38.b) * 0.05;
            var22 = Math.sqrt(this.v * this.v + this.x * this.x);
            if (var22 > 0.0) {
                this.v = this.v / var22 * (var22 + var39);
                this.x = this.x / var22 * (var22 + var39);
            }

            this.b(this.s, var38.b, this.u);
        }

        int var57 = py.c(this.s);
        int var40 = py.c(this.u);
        if (var57 != var1 || var40 != var3) {
            var22 = Math.sqrt(this.v * this.v + this.x * this.x);
            this.v = var22 * (var57 - var1);
            this.x = var22 * (var40 - var3);
        }

        if (var11) {
            double var41 = Math.sqrt(this.v * this.v + this.x * this.x);
            if (var41 > 0.01) {
                double var43 = 0.06;
                this.v = this.v + this.v / var41 * var43;
                this.x = this.x + this.x / var41 * var43;
            } else if (var9 == 1) {
                if (this.o.c(new cw(var1 - 1, var2, var3)).r()) {
                    this.v = 0.02;
                } else if (this.o.c(new cw(var1 + 1, var2, var3)).r()) {
                    this.v = -0.02;
                }
            } else if (var9 == 0) {
                if (this.o.c(new cw(var1, var2, var3 - 1)).r()) {
                    this.x = 0.02;
                } else if (this.o.c(new cw(var1, var2, var3 + 1)).r()) {
                    this.x = -0.02;
                }
            }
        }
    }

    @Override
    protected void n() {
        if (this.l != null) {
            this.v *= 0.997F;
            this.w *= 0.0;
            this.x *= 0.997F;
        } else {
            this.v *= 0.96F;
            this.w *= 0.0;
            this.x *= 0.96F;
        }
    }

    public bbg a(double var1, double var3, double var5) {
        int var7 = py.c(var1);
        int var8 = py.c(var3);
        int var9 = py.c(var5);
        if (ajq.c_(this.o, new cw(var7, var8 - 1, var9))) {
            var8--;
        }

        aju var10 = this.o.c(new cw(var7, var8, var9));
        if (ajq.a(var10)) {
            int var11 = this.o.g(new cw(var7, var8, var9));
            var3 = var8;
            if (((ajq)var10).h()) {
                var11 &= 7;
            }

            if (var11 >= 2 && var11 <= 5) {
                var3 = var8 + 1;
            }

            int[][] var12 = c[var11];
            double var13 = 0.0;
            double var15 = var7 + 0.5 + var12[0][0] * 0.5;
            double var17 = var8 + 0.5 + var12[0][1] * 0.5;
            double var19 = var9 + 0.5 + var12[0][2] * 0.5;
            double var21 = var7 + 0.5 + var12[1][0] * 0.5;
            double var23 = var8 + 0.5 + var12[1][1] * 0.5;
            double var25 = var9 + 0.5 + var12[1][2] * 0.5;
            double var27 = var21 - var15;
            double var29 = (var23 - var17) * 2.0;
            double var31 = var25 - var19;
            if (var27 == 0.0) {
                var1 = var7 + 0.5;
                var13 = var5 - var9;
            } else if (var31 == 0.0) {
                var5 = var9 + 0.5;
                var13 = var1 - var7;
            } else {
                double var33 = var1 - var15;
                double var35 = var5 - var19;
                var13 = (var33 * var27 + var35 * var31) * 2.0;
            }

            var1 = var15 + var27 * var13;
            var3 = var17 + var29 * var13;
            var5 = var19 + var31 * var13;
            if (var29 < 0.0) {
                var3++;
            }

            if (var29 > 0.0) {
                var3 += 0.5;
            }

            return new bbg(var1, var3, var5);
        } else {
            return null;
        }
    }

    @Environment(EnvType.CLIENT)
    public bbg a(double var1, double var3, double var5, double var7) {
        int var9 = py.c(var1);
        int var10 = py.c(var3);
        int var11 = py.c(var5);
        if (ajq.c_(this.o, new cw(var9, var10 - 1, var11))) {
            var10--;
        }

        aju var12 = this.o.c(new cw(var9, var10, var11));
        if (!ajq.a(var12)) {
            return null;
        }

        int var13 = this.o.g(new cw(var9, var10, var11));
        if (((ajq)var12).h()) {
            var13 &= 7;
        }

        var3 = var10;
        if (var13 >= 2 && var13 <= 5) {
            var3 = var10 + 1;
        }

        int[][] var14 = c[var13];
        double var15 = var14[1][0] - var14[0][0];
        double var17 = var14[1][2] - var14[0][2];
        double var19 = Math.sqrt(var15 * var15 + var17 * var17);
        var15 /= var19;
        var17 /= var19;
        var1 += var15 * var7;
        var5 += var17 * var7;
        if (var14[0][1] != 0 && py.c(var1) - var9 == var14[0][0] && py.c(var5) - var11 == var14[0][2]) {
            var3 += var14[0][1];
        } else if (var14[1][1] != 0 && py.c(var1) - var9 == var14[1][0] && py.c(var5) - var11 == var14[1][2]) {
            var3 += var14[1][1];
        }

        return this.a(var1, var3, var5);
    }

    @Override
    protected void a(ea var1) {
        if (var1.n("CustomDisplayTile")) {
            if (var1.b("DisplayTile", 8)) {
                aju var2 = aju.b(var1.j("DisplayTile"));
                if (var2 == null) {
                    this.l(aju.b(ajz.a));
                } else {
                    this.l(aju.b(var2));
                }
            } else {
                this.l(var1.f("DisplayTile"));
            }

            this.m(var1.f("DisplayData"));
            this.n(var1.f("DisplayOffset"));
        }

        if (var1.b("CustomName", 8) && var1.j("CustomName").length() > 0) {
            this.b = var1.j("CustomName");
        }
    }

    @Override
    protected void b(ea var1) {
        if (this.y()) {
            var1.a("CustomDisplayTile", true);
            String var2 = aju.c.c(this.s());
            var1.a("DisplayTile", var2 == null ? "" : var2);
            var1.a("DisplayData", this.u());
            var1.a("DisplayOffset", this.w());
        }

        if (this.b != null && this.b.length() > 0) {
            var1.a("CustomName", this.b);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    public void g(ru var1) {
        if (!this.o.C) {
            if (var1 != this.l) {
                if (var1 instanceof sr
                    && !(var1 instanceof zh)
                    && !(var1 instanceof ws)
                    && this.r() == xm.a
                    && this.v * this.v + this.x * this.x > 0.01
                    && this.l == null
                    && var1.m == null) {
                    var1.a(this);
                }

                double var2 = var1.s - this.s;
                double var4 = var1.u - this.u;
                double var6 = var2 * var2 + var4 * var4;
                if (var6 >= 1.0E-4F) {
                    var6 = py.a(var6);
                    var2 /= var6;
                    var4 /= var6;
                    double var8 = 1.0 / var6;
                    if (var8 > 1.0) {
                        var8 = 1.0;
                    }

                    var2 *= var8;
                    var4 *= var8;
                    var2 *= 0.1F;
                    var4 *= 0.1F;
                    var2 *= 1.0F - this.Y;
                    var4 *= 1.0F - this.Y;
                    var2 *= 0.5;
                    var4 *= 0.5;
                    if (var1 instanceof xk) {
                        double var10 = var1.s - this.s;
                        double var12 = var1.u - this.u;
                        bbg var14 = new bbg(var10, 0.0, var12).a();
                        bbg var15 = new bbg(py.b(this.y * (float) Math.PI / 180.0F), 0.0, py.a(this.y * (float) Math.PI / 180.0F)).a();
                        double var16 = Math.abs(var14.b(var15));
                        if (var16 < 0.8F) {
                            return;
                        }

                        double var18 = var1.v + this.v;
                        double var20 = var1.x + this.x;
                        if (((xk)var1).r() == xm.c && this.r() != xm.c) {
                            this.v *= 0.2F;
                            this.x *= 0.2F;
                            this.g(var1.v - var2, 0.0, var1.x - var4);
                            var1.v *= 0.95F;
                            var1.x *= 0.95F;
                        } else if (((xk)var1).r() != xm.c && this.r() == xm.c) {
                            var1.v *= 0.2F;
                            var1.x *= 0.2F;
                            var1.g(this.v + var2, 0.0, this.x + var4);
                            this.v *= 0.95F;
                            this.x *= 0.95F;
                        } else {
                            var18 /= 2.0;
                            var20 /= 2.0;
                            this.v *= 0.2F;
                            this.x *= 0.2F;
                            this.g(var18 - var2, 0.0, var20 - var4);
                            var1.v *= 0.2F;
                            var1.x *= 0.2F;
                            var1.g(var18 + var2, 0.0, var20 + var4);
                        }
                    } else {
                        this.g(-var2, 0.0, -var4);
                        var1.g(var2 / 4.0, 0.0, var4 / 4.0);
                    }
                }
            }
        }
    }

    public void a(float var1) {
        this.af.b(19, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.e = var1;
        this.f = var3;
        this.g = var5;
        this.h = var7;
        this.i = var8;
        this.d = var9 + 2;
        this.v = this.at;
        this.w = this.au;
        this.x = this.av;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void i(double var1, double var3, double var5) {
        this.at = this.v = var1;
        this.au = this.w = var3;
        this.av = this.x = var5;
    }

    public float o() {
        return this.af.d(19);
    }

    public void j(int var1) {
        this.af.b(17, var1);
    }

    public int p() {
        return this.af.c(17);
    }

    public void k(int var1) {
        this.af.b(18, var1);
    }

    public int q() {
        return this.af.c(18);
    }

    public abstract xm r();

    public aju s() {
        if (!this.y()) {
            return this.t();
        }

        int var1 = this.C().c(20) & 65535;
        return aju.e(var1);
    }

    public aju t() {
        return ajz.a;
    }

    public int u() {
        return !this.y() ? this.v() : this.C().c(20) >> 16;
    }

    public int v() {
        return 0;
    }

    public int w() {
        return !this.y() ? this.x() : this.C().c(21);
    }

    public int x() {
        return 6;
    }

    public void l(int var1) {
        this.C().b(20, var1 & 65535 | this.u() << 16);
        this.a(true);
    }

    public void m(int var1) {
        this.C().b(20, aju.b(this.s()) & 65535 | var1 << 16);
        this.a(true);
    }

    public void n(int var1) {
        this.C().b(21, var1);
        this.a(true);
    }

    public boolean y() {
        return this.C().a(22) == 1;
    }

    public void a(boolean var1) {
        this.C().b(22, (byte)(var1 ? 1 : 0));
    }

    public void a(String var1) {
        this.b = var1;
    }

    @Override
    public String b_() {
        return this.b != null ? this.b : super.b_();
    }

    @Override
    public boolean d() {
        return this.b != null;
    }

    public String z() {
        return this.b;
    }

    @Override
    public fv c_() {
        if (this.d()) {
            gc var2 = new gc(this.b);
            var2.b().a(this.aE());
            var2.b().a(this.aB().toString());
            return var2;
        } else {
            gd var1 = new gd(this.b_());
            var1.b().a(this.aE());
            var1.b().a(this.aB().toString());
            return var1;
        }
    }
}

