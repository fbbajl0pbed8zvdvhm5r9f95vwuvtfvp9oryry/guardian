import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class zo extends ru {
    private int e = -1;
    private int f = -1;
    private int g = -1;
    private aju h;
    private boolean i;
    public sr a;
    private int at;
    private int au;
    public double b;
    public double c;
    public double d;

    public zo(ahn var1) {
        super(var1);
        this.a(1.0F, 1.0F);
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

    public zo(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1);
        this.a(1.0F, 1.0F);
        this.b(var2, var4, var6, this.y, this.z);
        this.b(var2, var4, var6);
        double var14 = py.a(var8 * var8 + var10 * var10 + var12 * var12);
        this.b = var8 / var14 * 0.1;
        this.c = var10 / var14 * 0.1;
        this.d = var12 / var14 * 0.1;
    }

    public zo(ahn var1, sr var2, double var3, double var5, double var7) {
        super(var1);
        this.a = var2;
        this.a(1.0F, 1.0F);
        this.b(var2.s, var2.t, var2.u, var2.y, var2.z);
        this.b(this.s, this.t, this.u);
        this.L = 0.0F;
        this.v = this.w = this.x = 0.0;
        var3 += this.Z.nextGaussian() * 0.4;
        var5 += this.Z.nextGaussian() * 0.4;
        var7 += this.Z.nextGaussian() * 0.4;
        double var9 = py.a(var3 * var3 + var5 * var5 + var7 * var7);
        this.b = var3 / var9 * 0.1;
        this.c = var5 / var9 * 0.1;
        this.d = var7 / var9 * 0.1;
    }

    @Override
    public void m_() {
        if (this.o.C || (this.a == null || !this.a.K) && this.o.e(new cw(this))) {
            super.m_();
            this.e(1);
            if (this.i) {
                if (this.o.c(new cw(this.e, this.f, this.g)) == this.h) {
                    this.at++;
                    if (this.at == 600) {
                        this.E();
                    }

                    return;
                }

                this.i = false;
                this.v = this.v * (this.Z.nextFloat() * 0.2F);
                this.w = this.w * (this.Z.nextFloat() * 0.2F);
                this.x = this.x * (this.Z.nextFloat() * 0.2F);
                this.at = 0;
                this.au = 0;
            } else {
                this.au++;
            }

            bbg var1 = new bbg(this.s, this.t, this.u);
            bbg var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            bbe var3 = this.o.a(var1, var2);
            var1 = new bbg(this.s, this.t, this.u);
            var2 = new bbg(this.s + this.v, this.t + this.w, this.u + this.x);
            if (var3 != null) {
                var2 = new bbg(var3.c.a, var3.c.b, var3.c.c);
            }

            ru var4 = null;
            List var5 = this.o.b(this, this.C.a(this.v, this.w, this.x).b(1.0, 1.0, 1.0));
            double var6 = 0.0;

            for (int var8 = 0; var8 < var5.size(); var8++) {
                ru var9 = (ru)var5.get(var8);
                if (var9.U() && (!var9.i(this.a) || this.au >= 25)) {
                    float var10 = 0.3F;
                    bbd var11 = var9.C.b(var10, var10, var10);
                    bbe var12 = var11.a(var1, var2);
                    if (var12 != null) {
                        double var13 = var1.f(var12.c);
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
                this.a(var3);
            }

            this.s = this.s + this.v;
            this.t = this.t + this.w;
            this.u = this.u + this.x;
            float var17 = py.a(this.v * this.v + this.x * this.x);
            this.y = (float)(Math.atan2(this.x, this.v) * 180.0 / (float) Math.PI) + 90.0F;
            this.z = (float)(Math.atan2(var17, this.w) * 180.0 / (float) Math.PI) - 90.0F;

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
            float var18 = this.e();
            if (this.P()) {
                for (int var19 = 0; var19 < 4; var19++) {
                    float var20 = 0.25F;
                    this.o.a("bubble", this.s - this.v * var20, this.t - this.w * var20, this.u - this.x * var20, this.v, this.w, this.x);
                }

                var18 = 0.8F;
            }

            this.v = this.v + this.b;
            this.w = this.w + this.c;
            this.x = this.x + this.d;
            this.v *= var18;
            this.w *= var18;
            this.x *= var18;
            this.o.a("smoke", this.s, this.t + 0.5, this.u, 0.0, 0.0, 0.0);
            this.b(this.s, this.t, this.u);
        } else {
            this.E();
        }
    }

    protected float e() {
        return 0.95F;
    }

    protected abstract void a(bbe var1);

    @Override
    public void b(ea var1) {
        var1.a("xTile", (short)this.e);
        var1.a("yTile", (short)this.f);
        var1.a("zTile", (short)this.g);
        String var2 = aju.c.c(this.h);
        var1.a("inTile", var2 == null ? "" : var2);
        var1.a("inGround", (byte)(this.i ? 1 : 0));
        var1.a("direction", this.a(this.v, this.w, this.x));
    }

    @Override
    public void a(ea var1) {
        this.e = var1.e("xTile");
        this.f = var1.e("yTile");
        this.g = var1.e("zTile");
        if (var1.b("inTile", 8)) {
            this.h = aju.b(var1.j("inTile"));
        } else {
            this.h = aju.e(var1.d("inTile") & 255);
        }

        this.i = var1.d("inGround") == 1;
        if (var1.b("direction", 9)) {
            ei var2 = var1.c("direction", 6);
            this.v = var2.d(0);
            this.w = var2.d(1);
            this.x = var2.d(2);
        } else {
            this.E();
        }
    }

    @Override
    public boolean U() {
        return true;
    }

    @Override
    public float ag() {
        return 1.0F;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.T();
        if (var1.j() != null) {
            bbg var3 = var1.j().ah();
            if (var3 != null) {
                this.v = var3.a;
                this.w = var3.b;
                this.x = var3.c;
                this.b = this.v * 0.1;
                this.c = this.w * 0.1;
                this.d = this.x * 0.1;
            }

            if (var1.j() instanceof sr) {
                this.a = (sr)var1.j();
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return 15728880;
    }
}

