import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zp extends ru {
    private int a;
    private int b;

    public zp(ahn var1) {
        super(var1);
        this.a(0.25F, 0.25F);
    }

    @Override
    protected void c() {
        this.af.a(8, 5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean a(double var1) {
        return var1 < 4096.0;
    }

    public zp(ahn var1, double var2, double var4, double var6, ado var8) {
        super(var1);
        this.a = 0;
        this.a(0.25F, 0.25F);
        this.b(var2, var4, var6);
        this.L = 0.0F;
        byte var9 = 1;
        if (var8 != null && var8.p()) {
            this.af.b(8, var8);
            ea var10 = var8.q();
            ea var11 = var10.m("Fireworks");
            if (var11 != null) {
                var9 += var11.d("Flight");
            }
        }

        this.v = this.Z.nextGaussian() * 0.001;
        this.x = this.Z.nextGaussian() * 0.001;
        this.w = 0.05;
        this.b = 10 * var9 + this.Z.nextInt(6) + this.Z.nextInt(7);
    }

    @Override
    public void m_() {
        this.S = this.s;
        this.T = this.t;
        this.U = this.u;
        super.m_();
        this.v *= 1.15;
        this.x *= 1.15;
        this.w += 0.04;
        this.d(this.v, this.w, this.x);
        float var1 = py.a(this.v * this.v + this.x * this.x);
        this.y = (float)(Math.atan2(this.v, this.x) * 180.0 / (float) Math.PI);
        this.z = (float)(Math.atan2(this.w, var1) * 180.0 / (float) Math.PI);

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
        if (this.a == 0) {
            this.o.a(this, "fireworks.launch", 3.0F, 1.0F);
        }

        this.a++;
        if (this.o.C && this.a % 2 < 2) {
            this.o.a("fireworksSpark", this.s, this.t - 0.3, this.u, this.Z.nextGaussian() * 0.05, -this.w * 0.5, this.Z.nextGaussian() * 0.05);
        }

        if (!this.o.C && this.a > this.b) {
            this.o.a(this, (byte)17);
            this.E();
        }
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

    @Environment(EnvType.CLIENT)
    @Override
    public void a(byte var1) {
        if (var1 == 17 && this.o.C) {
            ado var2 = this.af.f(8);
            ea var3 = null;
            if (var2 != null && var2.p()) {
                var3 = var2.q().m("Fireworks");
            }

            this.o.a(this.s, this.t, this.u, this.v, this.w, this.x, var3);
        }

        super.a(var1);
    }

    @Override
    public void b(ea var1) {
        var1.a("Life", this.a);
        var1.a("LifeTime", this.b);
        ado var2 = this.af.f(8);
        if (var2 != null) {
            ea var3 = new ea();
            var2.b(var3);
            var1.a("FireworksItem", var3);
        }
    }

    @Override
    public void a(ea var1) {
        this.a = var1.f("Life");
        this.b = var1.f("LifeTime");
        ea var2 = var1.m("FireworksItem");
        if (var2 != null) {
            ado var3 = ado.a(var2);
            if (var3 != null) {
                this.af.b(8, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Override
    public float c(float var1) {
        return super.c(var1);
    }

    @Override
    public boolean aw() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return super.b(var1);
    }
}

