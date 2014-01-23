import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class zn extends ru {
    private double a;
    private double b;
    private double c;
    private int d;
    private boolean e;

    public zn(ahn var1) {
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

    public zn(ahn var1, double var2, double var4, double var6) {
        super(var1);
        this.d = 0;
        this.a(0.25F, 0.25F);
        this.b(var2, var4, var6);
        this.L = 0.0F;
    }

    public void a(cw var1) {
        double var2 = var1.n();
        int var4 = var1.o();
        double var5 = var1.p();
        double var7 = var2 - this.s;
        double var9 = var5 - this.u;
        float var11 = py.a(var7 * var7 + var9 * var9);
        if (var11 > 12.0F) {
            this.a = this.s + var7 / var11 * 12.0;
            this.c = this.u + var9 / var11 * 12.0;
            this.b = this.t + 8.0;
        } else {
            this.a = var2;
            this.b = var4;
            this.c = var5;
        }

        this.d = 0;
        this.e = this.Z.nextInt(5) > 0;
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

    @Override
    public void m_() {
        this.S = this.s;
        this.T = this.t;
        this.U = this.u;
        super.m_();
        this.s = this.s + this.v;
        this.t = this.t + this.w;
        this.u = this.u + this.x;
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
        if (!this.o.C) {
            double var2 = this.a - this.s;
            double var4 = this.c - this.u;
            float var6 = (float)Math.sqrt(var2 * var2 + var4 * var4);
            float var7 = (float)Math.atan2(var4, var2);
            double var8 = var1 + (var6 - var1) * 0.0025;
            if (var6 < 1.0F) {
                var8 *= 0.8;
                this.w *= 0.8;
            }

            this.v = Math.cos(var7) * var8;
            this.x = Math.sin(var7) * var8;
            if (this.t < this.b) {
                this.w = this.w + (1.0 - this.w) * 0.015F;
            } else {
                this.w = this.w + (-1.0 - this.w) * 0.015F;
            }
        }

        float var10 = 0.25F;
        if (this.P()) {
            for (int var3 = 0; var3 < 4; var3++) {
                this.o.a("bubble", this.s - this.v * var10, this.t - this.w * var10, this.u - this.x * var10, this.v, this.w, this.x);
            }
        } else {
            this.o
                .a(
                    "portal",
                    this.s - this.v * var10 + this.Z.nextDouble() * 0.6 - 0.3,
                    this.t - this.w * var10 - 0.5,
                    this.u - this.x * var10 + this.Z.nextDouble() * 0.6 - 0.3,
                    this.v,
                    this.w,
                    this.x
                );
        }

        if (!this.o.C) {
            this.b(this.s, this.t, this.u);
            this.d++;
            if (this.d > 80 && !this.o.C) {
                this.E();
                if (this.e) {
                    this.o.d(new xj(this.o, this.s, this.t, this.u, new ado(adp.bv)));
                } else {
                    this.o.b(2003, new cw(this), 0);
                }
            }
        }
    }

    @Override
    public void b(ea var1) {
    }

    @Override
    public void a(ea var1) {
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public float Z() {
        return 0.0F;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        return 15728880;
    }

    @Override
    public boolean aw() {
        return false;
    }
}

