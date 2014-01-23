import java.util.List;
import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.server.MinecraftServer;

public abstract class ru {
    private static int a;
    private int b;
    public double j;
    public boolean k;
    public ru l;
    public ru m;
    public boolean n;
    public ahn o;
    public double p;
    public double q;
    public double r;
    public double s;
    public double t;
    public double u;
    public double v;
    public double w;
    public double x;
    public float y;
    public float z;
    public float A;
    public float B;
    public bbd C;
    public boolean D;
    public boolean E;
    public boolean F;
    public boolean G;
    public boolean H;
    protected boolean I;
    protected boolean J;
    public boolean K;
    public float L;
    public float M;
    public float N;
    public float O;
    public float P;
    public float Q;
    public float R;
    private int d;
    public double S;
    public double T;
    public double U;
    public float V;
    public float W;
    public boolean X;
    public float Y;
    protected Random Z;
    public int aa;
    public int ab;
    private int e;
    protected boolean ac;
    public int ad;
    private boolean f;
    protected boolean ae;
    protected ta af;
    private double g;
    private double h;
    public boolean ag;
    public int ah;
    public int ai;
    public int aj;
    @Environment(EnvType.CLIENT)
    public int bZ;
    @Environment(EnvType.CLIENT)
    public int ca;
    @Environment(EnvType.CLIENT)
    public int cb;
    public boolean ak;
    public boolean al;
    public int am;
    protected boolean an;
    protected int ao;
    public int ap;
    protected int aq;
    private boolean i;
    protected UUID ar;
    public sa as;

    public int A() {
        return this.b;
    }

    public void d(int var1) {
        this.b = var1;
    }

    public void B() {
        this.E();
    }

    public ru(ahn var1) {
        this.b = a++;
        this.j = 1.0;
        this.C = new bbd(0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        this.J = false;
        this.M = 0.6F;
        this.N = 1.8F;
        this.d = 1;
        this.Z = new Random();
        this.ab = 1;
        this.f = true;
        this.ar = UUID.randomUUID();
        this.as = sa.b;
        this.o = var1;
        this.b(0.0, 0.0, 0.0);
        if (var1 != null) {
            this.ap = var1.s.r();
        }

        this.af = new ta(this);
        this.af.a(0, Byte.valueOf((byte)0));
        this.af.a(1, Short.valueOf((short)300));
        this.c();
    }

    protected abstract void c();

    public ta C() {
        return this.af;
    }

    @Override
    public boolean equals(Object var1) {
        return var1 instanceof ru ? ((ru)var1).b == this.b : false;
    }

    @Override
    public int hashCode() {
        return this.b;
    }

    @Environment(EnvType.CLIENT)
    protected void D() {
        if (this.o != null) {
            while (this.t > 0.0) {
                this.b(this.s, this.t, this.u);
                if (this.o.a(this, this.C).isEmpty()) {
                    break;
                }

                this.t++;
            }

            this.v = this.w = this.x = 0.0;
            this.z = 0.0F;
        }
    }

    public void E() {
        this.K = true;
    }

    protected void a(float var1, float var2) {
        if (var1 != this.M || var2 != this.N) {
            float var3 = this.M;
            this.M = var1;
            this.N = var2;
            this.C = new bbd(this.C.a, this.C.b, this.C.c, this.C.a + this.M, this.C.b + this.N, this.C.c + this.M);
            if (this.M > var3 && !this.f && !this.o.C) {
                this.d(var3 - this.M, 0.0, var3 - this.M);
            }
        }

        float var4 = var1 % 2.0F;
        if (var4 < 0.375) {
            this.as = sa.a;
        } else if (var4 < 0.75) {
            this.as = sa.b;
        } else if (var4 < 1.0) {
            this.as = sa.c;
        } else if (var4 < 1.375) {
            this.as = sa.d;
        } else if (var4 < 1.75) {
            this.as = sa.e;
        } else {
            this.as = sa.f;
        }
    }

    protected void b(float var1, float var2) {
        this.y = var1 % 360.0F;
        this.z = var2 % 360.0F;
    }

    public void b(double var1, double var3, double var5) {
        this.s = var1;
        this.t = var3;
        this.u = var5;
        float var7 = this.M / 2.0F;
        float var8 = this.N;
        this.C = new bbd(var1 - var7, var3 - this.L + this.V, var5 - var7, var1 + var7, var3 - this.L + this.V + var8, var5 + var7);
    }

    @Environment(EnvType.CLIENT)
    public void c(float var1, float var2) {
        float var3 = this.z;
        float var4 = this.y;
        this.y = (float)(this.y + var1 * 0.15);
        this.z = (float)(this.z - var2 * 0.15);
        if (this.z < -90.0F) {
            this.z = -90.0F;
        }

        if (this.z > 90.0F) {
            this.z = 90.0F;
        }

        this.B = this.B + (this.z - var3);
        this.A = this.A + (this.y - var4);
    }

    public void m_() {
        this.F();
    }

    public void F() {
        this.o.A.a("entityBaseTick");
        if (this.m != null && this.m.K) {
            this.m = null;
        }

        this.O = this.P;
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.B = this.z;
        this.A = this.y;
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

        if (this.ap() && !this.P()) {
            int var6 = py.c(this.s);
            int var7 = py.c(this.t - 0.2F - this.L);
            int var8 = py.c(this.u);
            cw var4 = new cw(var6, var7, var8);
            aju var5 = this.o.c(var4);
            if (var5.o() != ayc.a) {
                this.o
                    .a(
                        "blockcrack_" + aju.b(var5) + "_" + this.o.g(var4),
                        this.s + (this.Z.nextFloat() - 0.5) * this.M,
                        this.C.b + 0.1,
                        this.u + (this.Z.nextFloat() - 0.5) * this.M,
                        -this.v * 4.0,
                        1.5,
                        -this.x * 4.0
                    );
            }
        }

        this.Q();
        if (this.o.C) {
            this.e = 0;
        } else if (this.e > 0) {
            if (this.ae) {
                this.e -= 4;
                if (this.e < 0) {
                    this.e = 0;
                }
            } else {
                if (this.e % 20 == 0) {
                    this.a(ri.b, 1.0F);
                }

                this.e--;
            }
        }

        if (this.S()) {
            this.H();
            this.R *= 0.5F;
        }

        if (this.t < -64.0) {
            this.J();
        }

        if (!this.o.C) {
            this.b(0, this.e > 0);
        }

        this.f = false;
        this.o.A.b();
    }

    public int G() {
        return 0;
    }

    protected void H() {
        if (!this.ae) {
            this.a(ri.c, 4.0F);
            this.e(15);
        }
    }

    public void e(int var1) {
        int var2 = var1 * 20;
        var2 = ags.a(this, var2);
        if (this.e < var2) {
            this.e = var2;
        }
    }

    public void I() {
        this.e = 0;
    }

    protected void J() {
        this.E();
    }

    public boolean c(double var1, double var3, double var5) {
        bbd var7 = this.C.c(var1, var3, var5);
        return this.a(var7);
    }

    private boolean a(bbd var1) {
        return this.o.a(this, var1).isEmpty() && !this.o.d(var1);
    }

    public void d(double var1, double var3, double var5) {
        if (this.X) {
            this.C = this.C.c(var1, var3, var5);
            this.n();
        } else {
            this.o.A.a("move");
            this.V *= 0.4F;
            double var7 = this.s;
            double var9 = this.t;
            double var11 = this.u;
            double var13 = this.w;
            if (this.I) {
                this.I = false;
                var1 *= 0.25;
                var3 *= 0.05F;
                var5 *= 0.25;
                this.v = 0.0;
                this.w = 0.0;
                this.x = 0.0;
            }

            double var15 = var1;
            double var17 = var3;
            double var19 = var5;
            boolean var21 = this.D && this.ao() && this instanceof zh;
            if (var21) {
                double var22 = 0.05;

                while (var1 != 0.0 && this.o.a(this, this.C.c(var1, -1.0, 0.0)).isEmpty()) {
                    if (var1 < var22 && var1 >= -var22) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var22;
                    } else {
                        var1 += var22;
                    }

                    var15 = var1;
                }

                for (; var5 != 0.0 && this.o.a(this, this.C.c(0.0, -1.0, var5)).isEmpty(); var19 = var5) {
                    if (var5 < var22 && var5 >= -var22) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var22;
                    } else {
                        var5 += var22;
                    }
                }

                for (; var1 != 0.0 && var5 != 0.0 && this.o.a(this, this.C.c(var1, -1.0, var5)).isEmpty(); var19 = var5) {
                    if (var1 < var22 && var1 >= -var22) {
                        var1 = 0.0;
                    } else if (var1 > 0.0) {
                        var1 -= var22;
                    } else {
                        var1 += var22;
                    }

                    var15 = var1;
                    if (var5 < var22 && var5 >= -var22) {
                        var5 = 0.0;
                    } else if (var5 > 0.0) {
                        var5 -= var22;
                    } else {
                        var5 += var22;
                    }
                }
            }

            List var41 = this.o.a(this, this.C.a(var1, var3, var5));
            bbd var23 = this.C;

            for (bbd var25 : var41) {
                var3 = var25.b(this.C, var3);
            }

            this.C = this.C.c(0.0, var3, 0.0);
            if (this.J && var17 != var3) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            boolean var42 = this.D || var17 != var3 && var17 < 0.0;

            for (bbd var26 : var41) {
                var1 = var26.a(this.C, var1);
            }

            this.C = this.C.c(var1, 0.0, 0.0);
            if (this.J && var15 != var1) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            for (bbd var47 : var41) {
                var5 = var47.c(this.C, var5);
            }

            this.C = this.C.c(0.0, 0.0, var5);
            if (this.J && var19 != var5) {
                var5 = 0.0;
                var3 = 0.0;
                var1 = 0.0;
            }

            if (this.W > 0.0F && var42 && (var21 || this.V < 0.05F) && (var15 != var1 || var19 != var5)) {
                double var45 = var1;
                double var27 = var3;
                double var29 = var5;
                bbd var31 = this.C;
                this.C = var23;
                var1 = var15;
                var3 = this.W;
                var5 = var19;
                List var32 = this.o.a(this, this.C.a(var1, var3, var5));

                for (bbd var34 : var32) {
                    var3 = var34.b(this.C, var3);
                }

                this.C = this.C.c(0.0, var3, 0.0);
                if (this.J && var17 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (bbd var57 : var32) {
                    var1 = var57.a(this.C, var1);
                }

                this.C = this.C.c(var1, 0.0, 0.0);
                if (this.J && var15 != var1) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                for (bbd var58 : var32) {
                    var5 = var58.c(this.C, var5);
                }

                this.C = this.C.c(0.0, 0.0, var5);
                if (this.J && var19 != var5) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                }

                if (this.J && var17 != var3) {
                    var5 = 0.0;
                    var3 = 0.0;
                    var1 = 0.0;
                } else {
                    var3 = -this.W;

                    for (bbd var59 : var32) {
                        var3 = var59.b(this.C, var3);
                    }

                    this.C = this.C.c(0.0, var3, 0.0);
                }

                if (var45 * var45 + var29 * var29 >= var1 * var1 + var5 * var5) {
                    var1 = var45;
                    var3 = var27;
                    var5 = var29;
                    this.C = var31;
                }
            }

            this.o.A.b();
            this.o.A.a("rest");
            this.n();
            this.E = var15 != var1 || var19 != var5;
            this.F = var17 != var3;
            this.D = var17 != var3 && var17 < 0.0;
            this.G = this.E || this.F;
            int var46 = py.c(this.s);
            int var48 = py.c(this.t - 0.2F - this.L);
            int var49 = py.c(this.u);
            cw var28 = new cw(var46, var48, var49);
            aju var50 = this.o.c(var28);
            if (var50.o() == ayc.a) {
                aju var30 = this.o.c(var28.b());
                int var52 = var30.b();
                if (var52 == 11 || var52 == 32 || var52 == 21) {
                    var50 = var30;
                    var28 = var28.b();
                }
            }

            this.a(var3, this.D, var50, var28);
            if (var15 != var1) {
                this.v = 0.0;
            }

            if (var19 != var5) {
                this.x = 0.0;
            }

            if (var17 != var3) {
                var50.a(this.o, this);
            }

            double var51 = this.s - var7;
            double var53 = this.t - var9;
            double var60 = this.u - var11;
            if (this.f_() && !var21 && this.m == null) {
                if (var50 != ajz.ap) {
                    var53 = 0.0;
                }

                if (var50 != null && this.D) {
                    var50.b(this.o, var28, this);
                }

                this.P = (float)(this.P + py.a(var51 * var51 + var60 * var60) * 0.6);
                this.Q = (float)(this.Q + py.a(var51 * var51 + var53 * var53 + var60 * var60) * 0.6);
                if (this.Q > this.d && var50.o() != ayc.a) {
                    this.d = (int)this.Q + 1;
                    if (this.P()) {
                        float var36 = py.a(this.v * this.v * 0.2F + this.w * this.w + this.x * this.x * 0.2F) * 0.35F;
                        if (var36 > 1.0F) {
                            var36 = 1.0F;
                        }

                        this.a(this.K(), var36, 1.0F + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.4F);
                    }

                    this.a(var28, var50);
                }
            }

            try {
                this.L();
            } catch (Throwable var39) {
                b var37 = b.a(var39, "Checking entity block collision");
                j var38 = var37.a("Entity being checked for collision");
                this.a(var38);
                throw new q(var37);
            }

            boolean var61 = this.O();
            if (this.o.e(this.C.d(0.001, 0.001, 0.001))) {
                this.f(1);
                if (!var61) {
                    this.e++;
                    if (this.e == 0) {
                        this.e(8);
                    }
                }
            } else if (this.e <= 0) {
                this.e = -this.ab;
            }

            if (var61 && this.e > 0) {
                this.a("random.fizz", 0.7F, 1.6F + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.4F);
                this.e = -this.ab;
            }

            this.o.A.b();
        }
    }

    private void n() {
        this.s = (this.C.a + this.C.d) / 2.0;
        this.t = this.C.b + this.L - this.V;
        this.u = (this.C.c + this.C.f) / 2.0;
    }

    protected String K() {
        return "game.neutral.swim";
    }

    protected void L() {
        cw var1 = new cw(this.C.a + 0.001, this.C.b + 0.001, this.C.c + 0.001);
        cw var2 = new cw(this.C.d - 0.001, this.C.e - 0.001, this.C.f - 0.001);
        if (this.o.a(var1, var2)) {
            for (int var3 = var1.n(); var3 <= var2.n(); var3++) {
                for (int var4 = var1.o(); var4 <= var2.o(); var4++) {
                    for (int var5 = var1.p(); var5 <= var2.p(); var5++) {
                        cw var6 = new cw(var3, var4, var5);
                        aju var7 = this.o.c(var6);

                        try {
                            var7.a(this.o, var6, this);
                        } catch (Throwable var11) {
                            b var9 = b.a(var11, "Colliding entity with block");
                            j var10 = var9.a("Block being collided with");
                            j.a(var10, var6, var7, this.o.g(var6));
                            throw new q(var9);
                        }
                    }
                }
            }
        }
    }

    protected void a(cw var1, aju var2) {
        ajy var3 = var2.H;
        if (this.o.c(var1.a()) == ajz.aC) {
            var3 = ajz.aC.H;
            this.a(var3.e(), var3.c() * 0.15F, var3.d());
        } else if (!var2.o().d()) {
            this.a(var3.e(), var3.c() * 0.15F, var3.d());
        }
    }

    public void a(String var1, float var2, float var3) {
        this.o.a(this, var1, var2, var3);
    }

    protected boolean f_() {
        return true;
    }

    protected void a(double var1, boolean var3, aju var4, cw var5) {
        if (var3) {
            if (this.R > 0.0F) {
                if (var4 != null) {
                    var4.a(this.o, var5, this, this.R);
                } else {
                    this.e(this.R, 1.0F);
                }

                this.R = 0.0F;
            }
        } else if (var1 < 0.0) {
            this.R = (float)(this.R - var1);
        }
    }

    public bbd M() {
        return null;
    }

    protected void f(int var1) {
        if (!this.ae) {
            this.a(ri.a, var1);
        }
    }

    public final boolean N() {
        return this.ae;
    }

    public void e(float var1, float var2) {
        if (this.l != null) {
            this.l.e(var1, var2);
        }
    }

    public boolean O() {
        return this.ac || this.o.B(new cw(this.s, this.t, this.u)) || this.o.B(new cw(this.s, this.t + this.N, this.u));
    }

    public boolean P() {
        return this.ac;
    }

    public boolean Q() {
        if (this.o.a(this.C.b(0.0, -0.4F, 0.0).d(0.001, 0.001, 0.001), ayc.h, this)) {
            if (!this.ac && !this.f) {
                float var1 = py.a(this.v * this.v * 0.2F + this.w * this.w + this.x * this.x * 0.2F) * 0.2F;
                if (var1 > 1.0F) {
                    var1 = 1.0F;
                }

                this.a(this.R(), var1, 1.0F + (this.Z.nextFloat() - this.Z.nextFloat()) * 0.4F);
                float var2 = py.c(this.C.b);

                for (int var3 = 0; var3 < 1.0F + this.M * 20.0F; var3++) {
                    float var4 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M;
                    float var5 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M;
                    this.o.a("bubble", this.s + var4, var2 + 1.0F, this.u + var5, this.v, this.w - this.Z.nextFloat() * 0.2F, this.x);
                }

                for (int var6 = 0; var6 < 1.0F + this.M * 20.0F; var6++) {
                    float var7 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M;
                    float var8 = (this.Z.nextFloat() * 2.0F - 1.0F) * this.M;
                    this.o.a("splash", this.s + var7, var2 + 1.0F, this.u + var8, this.v, this.w, this.x);
                }
            }

            this.R = 0.0F;
            this.ac = true;
            this.e = 0;
        } else {
            this.ac = false;
        }

        return this.ac;
    }

    protected String R() {
        return "game.neutral.swim.splash";
    }

    public boolean a(ayc var1) {
        double var2 = this.t + this.h();
        int var4 = py.c(this.s);
        int var5 = py.d(py.c(var2));
        int var6 = py.c(this.u);
        aju var7 = this.o.c(new cw(var4, var5, var6));
        if (var7.o() == var1) {
            float var8 = amo.b(this.o.g(new cw(var4, var5, var6))) - 0.11111111F;
            float var9 = var5 + 1 - var8;
            return var2 < var9;
        } else {
            return false;
        }
    }

    public float h() {
        return 0.0F;
    }

    public boolean S() {
        return this.o.a(this.C.b(-0.1F, -0.4F, -0.1F), ayc.i);
    }

    public void a(float var1, float var2, float var3) {
        float var4 = var1 * var1 + var2 * var2;
        if (!(var4 < 1.0E-4F)) {
            var4 = py.c(var4);
            if (var4 < 1.0F) {
                var4 = 1.0F;
            }

            var4 = var3 / var4;
            var1 *= var4;
            var2 *= var4;
            float var5 = py.a(this.y * (float) Math.PI / 180.0F);
            float var6 = py.b(this.y * (float) Math.PI / 180.0F);
            this.v += var1 * var6 - var2 * var5;
            this.x += var2 * var6 + var1 * var5;
        }
    }

    public float c(float var1) {
        cw var2 = new cw(this.s, 0.0, this.u);
        if (this.o.e(var2)) {
            double var3 = (this.C.e - this.C.b) * 0.66;
            int var5 = py.c(this.t - this.L + var3);
            return this.o.o(var2.b(var5));
        } else {
            return 0.0F;
        }
    }

    @Environment(EnvType.CLIENT)
    public int b(float var1) {
        cw var2 = new cw(this.s, 0.0, this.u);
        if (this.o.e(var2)) {
            double var3 = (this.C.e - this.C.b) * 0.66;
            int var5 = py.c(this.t - this.L + var3);
            return this.o.b(var2.b(var5), 0);
        } else {
            return 0;
        }
    }

    public void a(ahn var1) {
        this.o = var1;
    }

    public void a(double var1, double var3, double var5, float var7, float var8) {
        this.p = this.s = var1;
        this.q = this.t = var3;
        this.r = this.u = var5;
        this.A = this.y = var7;
        this.B = this.z = var8;
        this.V = 0.0F;
        double var9 = this.A - var7;
        if (var9 < -180.0) {
            this.A += 360.0F;
        }

        if (var9 >= 180.0) {
            this.A -= 360.0F;
        }

        this.b(this.s, this.t, this.u);
        this.b(var7, var8);
    }

    public void a(cw var1, float var2, float var3) {
        this.b(var1.n() + 0.5, var1.o(), var1.p() + 0.5, var2, var3);
    }

    public void b(double var1, double var3, double var5, float var7, float var8) {
        this.S = this.p = this.s = var1;
        this.T = this.q = this.t = var3 + this.L;
        this.U = this.r = this.u = var5;
        this.y = var7;
        this.z = var8;
        this.b(this.s, this.t, this.u);
    }

    public float e(ru var1) {
        float var2 = (float)(this.s - var1.s);
        float var3 = (float)(this.t - var1.t);
        float var4 = (float)(this.u - var1.u);
        return py.c(var2 * var2 + var3 * var3 + var4 * var4);
    }

    public double e(double var1, double var3, double var5) {
        double var7 = this.s - var1;
        double var9 = this.t - var3;
        double var11 = this.u - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    public double b(cw var1) {
        return var1.c(this.s, this.t, this.u);
    }

    public double c(cw var1) {
        return var1.d(this.s, this.t, this.u);
    }

    public double f(double var1, double var3, double var5) {
        double var7 = this.s - var1;
        double var9 = this.t - var3;
        double var11 = this.u - var5;
        return py.a(var7 * var7 + var9 * var9 + var11 * var11);
    }

    public double f(ru var1) {
        double var2 = this.s - var1.s;
        double var4 = this.t - var1.t;
        double var6 = this.u - var1.u;
        return var2 * var2 + var4 * var4 + var6 * var6;
    }

    public void b_(zh var1) {
    }

    public void g(ru var1) {
        if (var1.l != this && var1.m != this) {
            double var2 = var1.s - this.s;
            double var4 = var1.u - this.u;
            double var6 = py.a(var2, var4);
            if (var6 >= 0.01F) {
                var6 = py.a(var6);
                var2 /= var6;
                var4 /= var6;
                double var8 = 1.0 / var6;
                if (var8 > 1.0) {
                    var8 = 1.0;
                }

                var2 *= var8;
                var4 *= var8;
                var2 *= 0.05F;
                var4 *= 0.05F;
                var2 *= 1.0F - this.Y;
                var4 *= 1.0F - this.Y;
                this.g(-var2, 0.0, -var4);
                var1.g(var2, 0.0, var4);
            }
        }
    }

    public void g(double var1, double var3, double var5) {
        this.v += var1;
        this.w += var3;
        this.x += var5;
        this.al = true;
    }

    protected void T() {
        this.H = true;
    }

    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.T();
        return false;
    }

    public boolean U() {
        return false;
    }

    public boolean V() {
        return false;
    }

    public void b(ru var1, int var2) {
    }

    @Environment(EnvType.CLIENT)
    public boolean h(double var1, double var3, double var5) {
        double var7 = this.s - var1;
        double var9 = this.t - var3;
        double var11 = this.u - var5;
        double var13 = var7 * var7 + var9 * var9 + var11 * var11;
        return this.a(var13);
    }

    @Environment(EnvType.CLIENT)
    public boolean a(double var1) {
        double var3 = this.C.a();
        var3 *= 64.0 * this.j;
        return var1 < var3 * var3;
    }

    public boolean c(ea var1) {
        String var2 = this.X();
        if (!this.K && var2 != null) {
            var1.a("id", var2);
            this.e(var1);
            return true;
        } else {
            return false;
        }
    }

    public boolean d(ea var1) {
        String var2 = this.X();
        if (!this.K && var2 != null && this.l == null) {
            var1.a("id", var2);
            this.e(var1);
            return true;
        } else {
            return false;
        }
    }

    public void e(ea var1) {
        try {
            var1.a("Pos", this.a(this.s, this.t + this.V, this.u));
            var1.a("Motion", this.a(this.v, this.w, this.x));
            var1.a("Rotation", this.a(this.y, this.z));
            var1.a("FallDistance", this.R);
            var1.a("Fire", (short)this.e);
            var1.a("Air", (short)this.as());
            var1.a("OnGround", this.D);
            var1.a("Dimension", this.ap);
            var1.a("Invulnerable", this.i);
            var1.a("PortalCooldown", this.am);
            var1.a("UUIDMost", this.aB().getMostSignificantBits());
            var1.a("UUIDLeast", this.aB().getLeastSignificantBits());
            this.b(var1);
            if (this.m != null) {
                ea var2 = new ea();
                if (this.m.c(var2)) {
                    var1.a("Riding", var2);
                }
            }
        } catch (Throwable var5) {
            b var3 = b.a(var5, "Saving entity NBT");
            j var4 = var3.a("Entity being saved");
            this.a(var4);
            throw new q(var3);
        }
    }

    public void f(ea var1) {
        try {
            ei var2 = var1.c("Pos", 6);
            ei var6 = var1.c("Motion", 6);
            ei var7 = var1.c("Rotation", 5);
            this.v = var6.d(0);
            this.w = var6.d(1);
            this.x = var6.d(2);
            if (Math.abs(this.v) > 10.0) {
                this.v = 0.0;
            }

            if (Math.abs(this.w) > 10.0) {
                this.w = 0.0;
            }

            if (Math.abs(this.x) > 10.0) {
                this.x = 0.0;
            }

            this.p = this.S = this.s = var2.d(0);
            this.q = this.T = this.t = var2.d(1);
            this.r = this.U = this.u = var2.d(2);
            this.A = this.y = var7.e(0);
            this.B = this.z = var7.e(1);
            this.R = var1.h("FallDistance");
            this.e = var1.e("Fire");
            this.h(var1.e("Air"));
            this.D = var1.n("OnGround");
            this.ap = var1.f("Dimension");
            this.i = var1.n("Invulnerable");
            this.am = var1.f("PortalCooldown");
            if (var1.b("UUIDMost", 4) && var1.b("UUIDLeast", 4)) {
                this.ar = new UUID(var1.g("UUIDMost"), var1.g("UUIDLeast"));
            } else if (var1.b("UUID", 8)) {
                this.ar = UUID.fromString(var1.j("UUID"));
            }

            this.b(this.s, this.t, this.u);
            this.b(this.y, this.z);
            this.a(var1);
            if (this.W()) {
                this.b(this.s, this.t, this.u);
            }
        } catch (Throwable var5) {
            b var3 = b.a(var5, "Loading entity NBT");
            j var4 = var3.a("Entity being loaded");
            this.a(var4);
            throw new q(var3);
        }
    }

    protected boolean W() {
        return true;
    }

    protected final String X() {
        return sc.b(this);
    }

    protected abstract void a(ea var1);

    protected abstract void b(ea var1);

    public void Y() {
    }

    protected ei a(double... var1) {
        ei var2 = new ei();

        for (double var6 : var1) {
            var2.a(new ed(var6));
        }

        return var2;
    }

    protected ei a(float... var1) {
        ei var2 = new ei();

        for (float var6 : var1) {
            var2.a(new ef(var6));
        }

        return var2;
    }

    public xj a(adm var1, int var2) {
        return this.a(var1, var2, 0.0F);
    }

    @Environment(EnvType.CLIENT)
    public float Z() {
        return this.N / 2.0F;
    }

    public xj a(adm var1, int var2, float var3) {
        return this.a(new ado(var1, var2, 0), var3);
    }

    public xj a(ado var1, float var2) {
        if (var1.b != 0 && var1.b() != null) {
            xj var3 = new xj(this.o, this.s, this.t + var2, this.u, var1);
            var3.j();
            this.o.d(var3);
            return var3;
        } else {
            return null;
        }
    }

    public boolean aa() {
        return !this.K;
    }

    public boolean ab() {
        for (int var1 = 0; var1 < 8; var1++) {
            double var2 = this.s + ((var1 >> 0) % 2 - 0.5F) * this.M * 0.8F;
            double var4 = this.t + ((var1 >> 1) % 2 - 0.5F) * 0.1F;
            double var6 = this.u + ((var1 >> 2) % 2 - 0.5F) * this.M * 0.8F;
            if (this.o.c(new cw(var2, var4 + this.h(), var6)).s()) {
                return true;
            }
        }

        return false;
    }

    public boolean c(zh var1) {
        return false;
    }

    public bbd h(ru var1) {
        return null;
    }

    public void ac() {
        if (this.m.K) {
            this.m = null;
        } else {
            this.v = 0.0;
            this.w = 0.0;
            this.x = 0.0;
            this.m_();
            if (this.m != null) {
                this.m.ad();
                this.h = this.h + (this.m.y - this.m.A);
                this.g = this.g + (this.m.z - this.m.B);

                while (this.h >= 180.0) {
                    this.h -= 360.0;
                }

                while (this.h < -180.0) {
                    this.h += 360.0;
                }

                while (this.g >= 180.0) {
                    this.g -= 360.0;
                }

                while (this.g < -180.0) {
                    this.g += 360.0;
                }

                double var1 = this.h * 0.5;
                double var3 = this.g * 0.5;
                float var5 = 10.0F;
                if (var1 > var5) {
                    var1 = var5;
                }

                if (var1 < -var5) {
                    var1 = -var5;
                }

                if (var3 > var5) {
                    var3 = var5;
                }

                if (var3 < -var5) {
                    var3 = -var5;
                }

                this.h -= var1;
                this.g -= var3;
            }
        }
    }

    public void ad() {
        if (this.l != null) {
            this.l.b(this.s, this.t + this.af() + this.l.ae(), this.u);
        }
    }

    public double ae() {
        return this.L;
    }

    public double af() {
        return this.N * 0.75;
    }

    public void a(ru var1) {
        this.g = 0.0;
        this.h = 0.0;
        if (var1 == null) {
            if (this.m != null) {
                this.b(this.m.s, this.m.C.b + this.m.N, this.m.u, this.y, this.z);
                this.m.l = null;
            }

            this.m = null;
        } else {
            if (this.m != null) {
                this.m.l = null;
            }

            if (var1 != null) {
                for (ru var2 = var1.m; var2 != null; var2 = var2.m) {
                    if (var2 == this) {
                        return;
                    }
                }
            }

            this.m = var1;
            var1.l = this;
        }
    }

    public float ag() {
        return 0.1F;
    }

    @Environment(EnvType.CLIENT)
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.b(var1, var3, var5);
        this.b(var7, var8);
        List var10 = this.o.a(this, this.C.d(0.03125, 0.0, 0.03125));
        if (!var10.isEmpty()) {
            double var11 = 0.0;

            for (bbd var14 : var10) {
                if (var14.e > var11) {
                    var11 = var14.e;
                }
            }

            var3 += var11 - this.C.b;
            this.b(var1, var3, var5);
        }
    }

    public bbg ah() {
        return null;
    }

    public void ai() {
        if (this.am > 0) {
            this.am = this.aj();
        } else {
            double var1 = this.p - this.s;
            double var3 = this.r - this.u;
            if (!this.o.C && !this.an) {
                int var5;
                if (py.e((float)var1) > py.e((float)var3)) {
                    var5 = var1 > 0.0 ? de.e.b() : de.f.b();
                } else {
                    var5 = var3 > 0.0 ? de.c.b() : de.d.b();
                }

                this.aq = var5;
            }

            this.an = true;
        }
    }

    public int aj() {
        return 300;
    }

    public ado[] al() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void i(double var1, double var3, double var5) {
        this.v = var1;
        this.w = var3;
        this.x = var5;
    }

    @Environment(EnvType.CLIENT)
    public void a(byte var1) {
    }

    @Environment(EnvType.CLIENT)
    public void ak() {
    }

    public void c(int var1, ado var2) {
    }

    public boolean am() {
        boolean var1 = this.o != null && this.o.C;
        return !this.ae && (this.e > 0 || var1 && this.g(0));
    }

    public boolean an() {
        return this.m != null;
    }

    public boolean ao() {
        return this.g(1);
    }

    public void b(boolean var1) {
        this.b(1, var1);
    }

    public boolean ap() {
        return this.g(3);
    }

    public void c(boolean var1) {
        this.b(3, var1);
    }

    public boolean aq() {
        return this.g(5);
    }

    @Environment(EnvType.CLIENT)
    public boolean d(zh var1) {
        return this.aq();
    }

    public void d(boolean var1) {
        this.b(5, var1);
    }

    public void e(boolean var1) {
        this.b(4, var1);
    }

    @Environment(EnvType.CLIENT)
    public boolean ar() {
        return this.g(4);
    }

    protected boolean g(int var1) {
        return (this.af.a(0) & 1 << var1) != 0;
    }

    protected void b(int var1, boolean var2) {
        byte var3 = this.af.a(0);
        if (var2) {
            this.af.b(0, (byte)(var3 | 1 << var1));
        } else {
            this.af.b(0, (byte)(var3 & ~(1 << var1)));
        }
    }

    public int as() {
        return this.af.b(1);
    }

    public void h(int var1) {
        this.af.b(1, (short)var1);
    }

    public void a(xg var1) {
        this.f(5);
        this.e++;
        if (this.e == 0) {
            this.e(8);
        }
    }

    public void a(sr var1) {
    }

    protected boolean j(double var1, double var3, double var5) {
        cw var7 = new cw(var1, var3, var5);
        double var8 = var1 - var7.n();
        double var10 = var3 - var7.o();
        double var12 = var5 - var7.p();
        List var14 = this.o.a(this.C);
        if (var14.isEmpty() && !this.o.t(var7)) {
            return false;
        }

        byte var15 = 3;
        double var16 = 9999.0;
        if (!this.o.t(var7.e()) && var8 < var16) {
            var16 = var8;
            var15 = 0;
        }

        if (!this.o.t(var7.f()) && 1.0 - var8 < var16) {
            var16 = 1.0 - var8;
            var15 = 1;
        }

        if (!this.o.t(var7.a()) && 1.0 - var10 < var16) {
            var16 = 1.0 - var10;
            var15 = 3;
        }

        if (!this.o.t(var7.c()) && var12 < var16) {
            var16 = var12;
            var15 = 4;
        }

        if (!this.o.t(var7.d()) && 1.0 - var12 < var16) {
            var16 = 1.0 - var12;
            var15 = 5;
        }

        float var18 = this.Z.nextFloat() * 0.2F + 0.1F;
        if (var15 == 0) {
            this.v = -var18;
        }

        if (var15 == 1) {
            this.v = var18;
        }

        if (var15 == 3) {
            this.w = var18;
        }

        if (var15 == 4) {
            this.x = -var18;
        }

        if (var15 == 5) {
            this.x = var18;
        }

        return true;
    }

    public void at() {
        this.I = true;
        this.R = 0.0F;
    }

    public String b_() {
        String var1 = sc.b(this);
        if (var1 == null) {
            var1 = "generic";
        }

        return dw.a("entity." + var1 + ".name");
    }

    public ru[] au() {
        return null;
    }

    public boolean i(ru var1) {
        return this == var1;
    }

    public float av() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    public void d(float var1) {
    }

    public boolean aw() {
        return true;
    }

    public boolean j(ru var1) {
        return false;
    }

    @Override
    public String toString() {
        return String.format(
            "%s['%s'/%d, l='%s', x=%.2f, y=%.2f, z=%.2f]",
            this.getClass().getSimpleName(),
            this.b_(),
            this.b,
            this.o == null ? "~NULL~" : this.o.O().k(),
            this.s,
            this.t,
            this.u
        );
    }

    public boolean b(ri var1) {
        return this.i && var1 != ri.i;
    }

    public void k(ru var1) {
        this.b(var1.s, var1.t, var1.u, var1.y, var1.z);
    }

    public void l(ru var1) {
        ea var2 = new ea();
        var1.e(var2);
        this.f(var2);
        this.am = var1.am;
        this.aq = var1.aq;
    }

    public void c(int var1) {
        if (!this.o.C && !this.K) {
            this.o.A.a("changeDimension");
            MinecraftServer var2 = MinecraftServer.H();
            int var3 = this.ap;
            nm var4 = var2.a(var3);
            nm var5 = var2.a(var1);
            this.ap = var1;
            if (var3 == 1 && var1 == 1) {
                var5 = var2.a(0);
                this.ap = 0;
            }

            this.o.e(this);
            this.K = false;
            this.o.A.a("reposition");
            var2.ag().a(this, var3, var4, var5);
            this.o.A.c("reloading");
            ru var6 = sc.a(sc.b(this), var5);
            if (var6 != null) {
                var6.l(this);
                if (var3 == 1 && var1 == 1) {
                    cw var7 = this.o.q(var5.L());
                    var6.a(var7, var6.y, var6.z);
                }

                var5.d(var6);
            }

            this.K = true;
            this.o.A.b();
            var4.j();
            var5.j();
            this.o.A.b();
        }
    }

    public float a(ahi var1, ahn var2, cw var3, aju var4) {
        return var4.a(this);
    }

    public boolean a(ahi var1, ahn var2, cw var3, aju var4, float var5) {
        return true;
    }

    public int ax() {
        return 3;
    }

    public int ay() {
        return this.aq;
    }

    public boolean az() {
        return false;
    }

    public void a(j var1) {
        var1.a("Entity Type", new rv(this));
        var1.a("Entity ID", this.b);
        var1.a("Entity Name", new rw(this));
        var1.a("Entity's Exact location", String.format("%.2f, %.2f, %.2f", this.s, this.t, this.u));
        var1.a("Entity's Block location", j.a(py.c(this.s), py.c(this.t), py.c(this.u)));
        var1.a("Entity's Momentum", String.format("%.2f, %.2f, %.2f", this.v, this.w, this.x));
        var1.a("Entity's Rider", new rx(this));
        var1.a("Entity's Vehicle", new ry(this));
    }

    public UUID aB() {
        return this.ar;
    }

    @Environment(EnvType.CLIENT)
    public boolean aA() {
        return this.am();
    }

    public boolean aC() {
        return true;
    }

    public fv c_() {
        gc var1 = new gc(this.b_());
        var1.b().a(this.aE());
        var1.b().a(this.aB().toString());
        return var1;
    }

    public void i(int var1) {
    }

    public de aD() {
        return de.b(py.c(this.y * 4.0F / 360.0F + 0.5) & 3);
    }

    protected fx aE() {
        ea var1 = new ea();
        String var2 = sc.b(this);
        var1.a("id", this.aB().toString());
        if (var2 != null) {
            var1.a("type", var2);
        }

        var1.a("name", this.b_());
        return new fx(fy.d, new gc(var1.toString()));
    }
}

