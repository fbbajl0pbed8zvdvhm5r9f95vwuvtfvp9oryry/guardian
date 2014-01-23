import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class zu extends ru implements zr {
    private int c = -1;
    private int d = -1;
    private int e = -1;
    private aju f;
    protected boolean a;
    public int b;
    private sr g;
    private String h;
    private int i;
    private int at;

    public zu(ahn var1) {
        super(var1);
        this.a(0.25F, 0.25F);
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

    public zu(ahn var1, sr var2) {
        super(var1);
        this.g = var2;
        this.a(0.25F, 0.25F);
        this.b(var2.s, var2.t + var2.h(), var2.u, var2.y, var2.z);
        this.s = this.s - py.b(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.t -= 0.1F;
        this.u = this.u - py.a(this.y / 180.0F * (float) Math.PI) * 0.16F;
        this.b(this.s, this.t, this.u);
        this.L = 0.0F;
        float var3 = 0.4F;
        this.v = -py.a(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var3;
        this.x = py.b(this.y / 180.0F * (float) Math.PI) * py.b(this.z / 180.0F * (float) Math.PI) * var3;
        this.w = -py.a((this.z + this.f()) / 180.0F * (float) Math.PI) * var3;
        this.c(this.v, this.w, this.x, this.e(), 1.0F);
    }

    public zu(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.i = 0;
        this.a(0.25F, 0.25F);
        this.b(var2, var4, var6);
        this.L = 0.0F;
    }

    protected float e() {
        return 1.5F;
    }

    protected float f() {
        return 0.0F;
    }

    @Override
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
        this.i = 0;
    }

    @Override
    public void m_() {
        this.S = this.s;
        this.T = this.t;
        this.U = this.u;
        super.m_();
        if (this.b > 0) {
            this.b--;
        }

        if (this.a) {
            if (this.o.c(new cw(this.c, this.d, this.e)) == this.f) {
                this.i++;
                if (this.i == 1200) {
                    this.E();
                }

                return;
            }

            this.a = false;
            this.v = this.v * (this.Z.nextFloat() * 0.2F);
            this.w = this.w * (this.Z.nextFloat() * 0.2F);
            this.x = this.x * (this.Z.nextFloat() * 0.2F);
            this.i = 0;
            this.at = 0;
        } else {
            this.at++;
        }

        bbg var1 = new bbg(this.s, this.t, this.u);
        bbg var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
        bbe var3 = this.o.a(var1, var2);
        var1 = new bbg(this.s, this.t, this.u);
        var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
        if (var3 != null) {
            var2 = new bbg(var3.c.a, var3.c.b, var3.c.c);
        }

        if (!this.o.C) {
            ru var4 = null;
            List var5 = this.o.b(this, this.C.a(this.v, this.w, this.x).b(1.0, 1.0, 1.0));
            double var6 = 0.0;
            sr var8 = this.i();

            for (int var9 = 0; var9 < var5.size(); var9++) {
                ru var10 = (ru)var5.get(var9);
                if (var10.U() && (var10 != var8 || this.at >= 5)) {
                    float var11 = 0.3F;
                    bbd var12 = var10.C.b(var11, var11, var11);
                    bbe var13 = var12.a(var1, var2);
                    if (var13 != null) {
                        double var14 = var1.f(var13.c);
                        if (var14 < var6 || var6 == 0.0) {
                            var4 = var10;
                            var6 = var14;
                        }
                    }
                }
            }

            if (var4 != null) {
                var3 = new bbe(var4);
            }
        }

        if (var3 != null) {
            if (var3.a == bbf.b && this.o.c(var3.a()) == ajz.aO) {
                this.ai();
            } else {
                this.a(var3);
            }
        }

        this.s = this.s + this.v;
        this.t = this.t + this.w;
        this.u = this.u + this.x;
        float var18 = py.a(this.v * this.v + this.x * this.x);
        this.y = (float)(Math.atan2(this.v, this.x) * 180.0 / (float) Math.PI);
        this.z = (float)(Math.atan2(this.w, var18) * 180.0 / (float) Math.PI);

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
        float var19 = 0.99F;
        float var20 = this.g();
        if (this.P()) {
            for (int var7 = 0; var7 < 4; var7++) {
                float var21 = 0.25F;
                this.o.a("bubble", this.s - this.v * var21, this.t - this.w * var21, this.u - this.x * var21, this.v, this.w, this.x);
            }

            var19 = 0.8F;
        }

        this.v *= var19;
        this.w *= var19;
        this.x *= var19;
        this.w -= var20;
        this.b(this.s, this.t, this.u);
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
        }
    }

    protected float g() {
        return 0.03F;
    }

    protected abstract void a(bbe var1);

    @Override
    public void b(ea var1) {
        var1.a("xTile", (short)this.c);
        var1.a("yTile", (short)this.d);
        var1.a("zTile", (short)this.e);
        String var2 = aju.c.c(this.f);
        var1.a("inTile", var2 == null ? "" : var2);
        var1.a("shake", (byte)this.b);
        var1.a("inGround", (byte)(this.a ? 1 : 0));
        if ((this.h == null || this.h.length() == 0) && this.g != null && this.g instanceof zh) {
            this.h = this.g.b_();
        }

        var1.a("ownerName", this.h == null ? "" : this.h);
    }

    @Override
    public void a(ea var1) {
        this.c = var1.e("xTile");
        this.d = var1.e("yTile");
        this.e = var1.e("zTile");
        if (var1.b("inTile", 8)) {
            this.f = aju.b(var1.j("inTile"));
        } else {
            this.f = aju.e(var1.d("inTile") & 255);
        }

        this.b = var1.d("shake") & 255;
        this.a = var1.d("inGround") == 1;
        this.h = var1.j("ownerName");
        if (this.h != null && this.h.length() == 0) {
            this.h = null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    public sr i() {
        if (this.g == null && this.h != null && this.h.length() > 0) {
            this.g = this.o.a(this.h);
        }

        return this.g;
    }
}

