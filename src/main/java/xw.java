import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class xw extends xk {
    private int a = -1;

    public xw(ahn var1) {
        super(var1);
    }

    public xw(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public xm r() {
        return xm.d;
    }

    @Override
    public aju t() {
        return ajz.W;
    }

    @Override
    public void m_() {
        super.m_();
        if (this.a > 0) {
            this.a--;
            this.o.a("smoke", this.s, this.t + 0.5, this.u, 0.0, 0.0, 0.0);
        } else if (this.a == 0) {
            this.c(this.v * this.v + this.x * this.x);
        }

        if (this.E) {
            double var1 = this.v * this.v + this.x * this.x;
            if (var1 >= 0.01F) {
                this.c(var1);
            }
        }
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        double var2 = this.v * this.v + this.x * this.x;
        if (!var1.c()) {
            this.a(new ado(ajz.W, 1), 0.0F);
        }

        if (var1.o() || var1.c() || var2 >= 0.01F) {
            this.c(var2);
        }
    }

    protected void c(double var1) {
        if (!this.o.C) {
            double var3 = Math.sqrt(var1);
            if (var3 > 5.0) {
                var3 = 5.0;
            }

            this.o.a(this, this.s, this.t, this.u, (float)(4.0 + this.Z.nextDouble() * 1.5 * var3), true);
            this.E();
        }
    }

    @Override
    public void e(float var1, float var2) {
        if (var1 >= 3.0F) {
            float var3 = var1 / 10.0F;
            this.c(var3 * var3);
        }

        super.e(var1, var2);
    }

    @Override
    public void a(int var1, int var2, int var3, boolean var4) {
        if (var4 && this.a < 0) {
            this.e();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 10) {
            this.e();
        } else {
            super.a(var1);
        }
    }

    public void e() {
        this.a = 80;
        if (!this.o.C) {
            this.o.a(this, (byte)10);
            this.o.a(this, "game.tnt.primed", 1.0F, 1.0F);
        }
    }

    public boolean g() {
        return this.a > -1;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        return this.a;
    }

    @Override
    public float a(ahi var1, ahn var2, cw var3, aju var4) {
        return !this.g() || !ajq.a(var4) && !ajq.c_(var2, var3.a()) ? super.a(var1, var2, var3, var4) : 0.0F;
    }

    @Override
    public boolean a(ahi var1, ahn var2, cw var3, aju var4, float var5) {
        return !this.g() || !ajq.a(var4) && !ajq.c_(var2, var3.a()) ? super.a(var1, var2, var3, var4, var5) : false;
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        if (var1.b("TNTFuse", 99)) {
            this.a = var1.f("TNTFuse");
        }
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        var1.a("TNTFuse", this.a);
    }
}

