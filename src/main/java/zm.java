import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zm extends ru implements zr {
    private int d = -1;
    private int e = -1;
    private int f = -1;
    private aju g;
    private int h;
    private boolean i;
    public int a;
    public int b;
    public ru c;
    private int at;
    private int au;
    private double av = 2.0;
    private int aw;

    public zm(ahn var1) {
        super(var1);
        this.j = 10.0;
        this.a(0.5F, 0.5F);
    }

    public zm(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.j = 10.0;
        this.a(0.5F, 0.5F);
        this.b(var2, var4, var6);
        this.L = 0.0F;
    }

    public zm(ahn var1, sr var2, sr var3, float var4, float var5) {
        super(var1);
        this.j = 10.0;
        this.c = var2;
        if (var2 instanceof zh) {
            this.a = 1;
        }

        this.t = var2.t + var2.h() - 0.1F;
        double var6 = var3.s - var2.s;
        double var8 = var3.C.b + var3.N / 3.0F - this.t;
        double var10 = var3.u - var2.u;
        double var12 = py.a(var6 * var6 + var10 * var10);
        if (!(var12 < 1.0E-7)) {
            float var14 = (float)(Math.atan2(var10, var6) * 180.0 / (float) Math.PI) - 90.0F;
            float var15 = (float)(-(Math.atan2(var8, var12) * 180.0 / (float) Math.PI));
            double var16 = var6 / var12;
            double var18 = var10 / var12;
            this.b(var2.s + var16, this.t, var2.u + var18, var14, var15);
            this.L = 0.0F;
            float var20 = (float)(var12 * 0.2F);
            this.c(var6, var8 + var20, var10, var4, var5);
        }
    }

    public zm(ahn var1, sr var2, float var3) {
        super(var1);
        this.j = 10.0;
        this.c = var2;
        if (var2 instanceof zh) {
            this.a = 1;
        }

        this.a(0.5F, 0.5F);
        this.b(var2.s, var2.t + var2.h(), var2.u, var2.y, var2.z);
        this.s = this.s - py.b(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.t -= 0.1F;
        this.u = this.u - py.a(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.b(this.s, this.t, this.u);
        this.L = 0.0F;
        this.v = -py.a(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI);
        this.x = py.b(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI);
        this.w = -py.a(this.z / 180.0F * (float) Math.PI);
        this.c(this.v, this.w, this.x, var3 * 1.5F, 1.0F);
    }

    @Override
    protected void c() {
        this.af.a(16, Byte.valueOf((byte)0));
    }

    @Override
    public void c(double var1, double var3, double var5, float var7, float var8) {
        float var9 = py.a(var1 * var1 + var3 * var3 + var5 * var5);
        var1 /= var9;
        var3 /= var9;
        var5 /= var9;
        var1 += this.Z.nextGaussian() * (this.Z.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var3 += this.Z.nextGaussian() * (this.Z.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var5 += this.Z.nextGaussian() * (this.Z.nextBoolean() ? -1 : 1) * 0.0075F * var8;
        var1 *= var7;
        var3 *= var7;
        var5 *= var7;
        this.v = var1;
        this.w = var3;
        this.x = var5;
        float var10 = py.a(var1 * var1 + var5 * var5);
        this.A = this.y = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
        this.B = this.z = (float)(Math.atan2(var3, var10) * 180.0 / (float) Math.PI);
        this.at = 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(double var1, double var3, double var5, float var7, float var8, int var9) {
        this.b(var1, var3, var5);
        this.b(var7, var8);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void i(double var1, double var3, double var5) {
        this.v = var1;
        this.w = var3;
        this.x = var5;
        if (this.B == 0.0F && this.A == 0.0F) {
            float var7 = py.a(var1 * var1 + var5 * var5);
            this.A = this.y = (float)(Math.atan2(var1, var5) * 180.0 / (float) Math.PI);
            this.B = this.z = (float)(Math.atan2(var3, var7) * 180.0 / (float) Math.PI);
            this.B = this.z;
            this.A = this.y;
            this.b(this.s, this.t, this.u, this.y, this.z);
            this.at = 0;
        }
    }

    @Override
    public void m_() {
        super.m_();
        if (this.B == 0.0F && this.A == 0.0F) {
            float var1 = py.a(this.v * this.v + this.x * this.x);
            this.A = this.y = (float)(Math.atan2(this.v, this.x) * 180.0 / (float) Math.PI);
            this.B = this.z = (float)(Math.atan2(this.w, var1) * 180.0 / (float) Math.PI);
        }

        cw var17 = new cw(this.d, this.e, this.f);
        aju var2 = this.o.c(var17);
        if (var2.o() != ayc.a) {
            var2.a((ahw)this.o, var17);
            bbd var3 = var2.a(this.o, var17);
            if (var3 != null && var3.a(new bbg(this.s, this.t, this.u))) {
                this.i = true;
            }
        }

        if (this.b > 0) {
            this.b--;
        }

        if (this.i) {
            int var20 = this.o.g(var17);
            if (var2 == this.g && var20 == this.h) {
                this.at++;
                if (this.at >= 1200) {
                    this.E();
                }
            } else {
                this.i = false;
                this.v = this.v * (this.Z.nextFloat() * 0.2F);
                this.w = this.w * (this.Z.nextFloat() * 0.2F);
                this.x = this.x * (this.Z.nextFloat() * 0.2F);
                this.at = 0;
                this.au = 0;
            }
        } else {
            this.au++;
            bbg var18 = new bbg(this.s, this.t, this.u);
            bbg var4 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            bbe var5 = this.o.a(var18, var4, false, true, false);
            var18 = new bbg(this.s, this.t, this.u);
            var4 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            if (var5 != null) {
                var4 = new bbg(var5.c.a, var5.c.b, var5.c.c);
            }

            ru var6 = null;
            List var7 = this.o.b(this, this.C.a(this.v, this.w, this.x).b(1.0, 1.0, 1.0));
            double var8 = 0.0;

            for (int var10 = 0; var10 < var7.size(); var10++) {
                ru var11 = (ru)var7.get(var10);
                if (var11.U() && (var11 != this.c || this.au >= 5)) {
                    float var12 = 0.3F;
                    bbd var13 = var11.C.b(var12, var12, var12);
                    bbe var14 = var13.a(var18, var4);
                    if (var14 != null) {
                        double var15 = var18.f(var14.c);
                        if (var15 < var8 || var8 == 0.0) {
                            var6 = var11;
                            var8 = var15;
                        }
                    }
                }
            }

            if (var6 != null) {
                var5 = new bbe(var6);
            }

            if (var5 != null && var5.d != null && var5.d instanceof zh) {
                zh var22 = (zh)var5.d;
                if (var22.bE.a || this.c instanceof zh && !((zh)this.c).a(var22)) {
                    var5 = null;
                }
            }

            if (var5 != null) {
                if (var5.d != null) {
                    float var23 = py.a(this.v * this.v + this.w * this.w + this.x * this.x);
                    int var27 = py.f(var23 * this.av);
                    if (this.f()) {
                        var27 += this.Z.nextInt(var27 / 2 + 2);
                    }

                    ri var29;
                    if (this.c == null) {
                        var29 = ri.a(this, this);
                    } else {
                        var29 = ri.a(this, this.c);
                    }

                    if (this.am() && !(var5.d instanceof yb)) {
                        var5.d.e(5);
                    }

                    if (var5.d.a(var29, var27)) {
                        if (var5.d instanceof sr) {
                            sr var31 = (sr)var5.d;
                            if (!this.o.C) {
                                var31.o(var31.bc() + 1);
                            }

                            if (this.aw > 0) {
                                float var33 = py.a(this.v * this.v + this.x * this.x);
                                if (var33 > 0.0F) {
                                    var5.d.g(this.v * this.aw * 0.6F / var33, 0.1, this.x * this.aw * 0.6F / var33);
                                }
                            }

                            if (this.c != null && this.c instanceof sr) {
                                agf.a(var31, this.c);
                                agf.b((sr)this.c, (ru)var31);
                            }

                            if (this.c != null && var5.d != this.c && var5.d instanceof zh && this.c instanceof np) {
                                ((np)this.c).a.a(new hj(6, 0.0F));
                            }
                        }

                        this.a("random.bowhit", (float)1.0F, 1.2F / (this.Z.nextFloat() * 0.2F + 0.9F));
                        if (!(var5.d instanceof yb)) {
                            this.E();
                        }
                    } else {
                        this.v *= -0.1F;
                        this.w *= -0.1F;
                        this.x *= -0.1F;
                        this.y += 180.0F;
                        this.A += 180.0F;
                        this.au = 0;
                    }
                } else {
                    this.d = var5.a().n();
                    this.e = var5.a().o();
                    this.f = var5.a().p();
                    this.g = var2;
                    this.h = this.o.g(new cw(this.d, this.e, this.f));
                    this.v = (float)(var5.c.a - this.s);
                    this.w = (float)(var5.c.b - this.t);
                    this.x = (float)(var5.c.c - this.u);
                    float var24 = py.a(this.v * this.v + this.w * this.w + this.x * this.x);
                    this.s = this.s - this.v / var24 * 0.05F;
                    this.t = this.t - this.w / var24 * 0.05F;
                    this.u = this.u - this.x / var24 * 0.05F;
                    this.a("random.bowhit", (float)1.0F, 1.2F / (this.Z.nextFloat() * 0.2F + 0.9F));
                    this.i = true;
                    this.b = 7;
                    this.a(false);
                    if (this.g.o() != ayc.a) {
                        this.g.a(this.o, new cw(this.d, this.e, this.f), this);
                    }
                }
            }

            if (this.f()) {
                for (int var25 = 0; var25 < 4; var25++) {
                    this.o
                        .a("crit", this.s + this.v * var25 / 4.0, this.t + this.w * var25 / 4.0, this.u + this.x * var25 / 4.0, -this.v, -this.w + 0.2, -this.x);
                }
            }

            this.s = this.s + this.v;
            this.t = this.t + this.w;
            this.u = this.u + this.x;
            float var26 = py.a(this.v * this.v + this.x * this.x);
            this.y = (float)(Math.atan2(this.v, this.x) * 180.0 / (float) Math.PI);
            this.z = (float)(Math.atan2(this.w, var26) * 180.0 / (float) Math.PI);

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
            float var28 = 0.99F;
            float var30 = 0.05F;
            if (this.P()) {
                for (int var32 = 0; var32 < 4; var32++) {
                    float var34 = 0.25F;
                    this.o.a("bubble", this.s - this.v * var34, this.t - this.w * var34, this.u - this.x * var34, this.v, this.w, this.x);
                }

                var28 = 0.8F;
            }

            if (this.O()) {
                this.I();
            }

            this.v *= var28;
            this.w *= var28;
            this.x *= var28;
            this.w -= var30;
            this.b(this.s, this.t, this.u);
            this.L();
        }
    }

    @Override
    public void b(ea var1) {
        var1.a("xTile", (short)this.d);
        var1.a("yTile", (short)this.e);
        var1.a("zTile", (short)this.f);
        var1.a("life", (short)this.at);
        String var2 = aju.c.c(this.g);
        var1.a("inTile", var2 == null ? "" : var2);
        var1.a("inData", (byte)this.h);
        var1.a("shake", (byte)this.b);
        var1.a("inGround", (byte)(this.i ? 1 : 0));
        var1.a("pickup", (byte)this.a);
        var1.a("damage", this.av);
    }

    @Override
    public void a(ea var1) {
        this.d = var1.e("xTile");
        this.e = var1.e("yTile");
        this.f = var1.e("zTile");
        this.at = var1.e("life");
        if (var1.b("inTile", 8)) {
            this.g = aju.b(var1.j("inTile"));
        } else {
            this.g = aju.e(var1.d("inTile") & 255);
        }

        this.h = var1.d("inData") & 255;
        this.b = var1.d("shake") & 255;
        this.i = var1.d("inGround") == 1;
        if (var1.b("damage", 99)) {
            this.av = var1.i("damage");
        }

        if (var1.b("pickup", 99)) {
            this.a = var1.d("pickup");
        } else if (var1.b("player", 99)) {
            this.a = var1.n("player") ? 1 : 0;
        }
    }

    @Override
    public void b_(zh var1) {
        if (!this.o.C && this.i && this.b <= 0) {
            boolean var2 = this.a == 1 || this.a == 2 && var1.bE.d;
            if (this.a == 1 && !var1.bm.a(new ado(adp.g, 1))) {
                var2 = false;
            }

            if (var2) {
                this.a("random.pop", (float)0.2F, ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.7F + 1.0F) * 2.0F);
                var1.a(this, 1);
                this.E();
            }
        }
    }

    @Override
    protected boolean f_() {
        return false;
    }

    public void b(double var1) {
        this.av = var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    public double e() {
        return this.av;
    }

    public void a(int var1) {
        this.aw = var1;
    }

    @Override
    public boolean aw() {
        return false;
    }

    public void a(boolean var1) {
        byte var2 = this.af.a(16);
        if (var1) {
            this.af.b(16, (byte)(var2 | 1));
        } else {
            this.af.b(16, (byte)(var2 & -2));
        }
    }

    public boolean f() {
        byte var1 = this.af.a(16);
        return (var1 & 1) != 0;
    }
}

