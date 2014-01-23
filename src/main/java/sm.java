import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class sm extends ru {
    public int a;
    public int b;
    public int c;
    private int d = 5;
    private int e;
    private zh f;
    private int g;

    public sm(ahn var1, double var2, double var4, double var6, int var8) {
        super(var1);
        this.a(0.5F, 0.5F);
        this.L = this.N / 2.0F;
        this.b(var2, var4, var6);
        this.y = (float)(Math.random() * 360.0);
        this.v = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.w = (float)(Math.random() * 0.2) * 2.0F;
        this.x = (float)(Math.random() * 0.2F - 0.1F) * 2.0F;
        this.e = var8;
    }

    @Override
    protected boolean f_() {
        return false;
    }

    public sm(ahn var1) {
        super(var1);
        this.a(0.25F, 0.25F);
        this.L = this.N / 2.0F;
    }

    @Override
    protected void c() {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(float var1) {
        float var2 = 0.5F;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        int var3 = super.b(var1);
        int var4 = var3 & 0xFF;
        int var5 = var3 >> 16 & 0xFF;
        var4 += (int)(var2 * 15.0F * 16.0F);
        if (var4 > 240) {
            var4 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public void m_() {
        super.m_();
        if (this.c > 0) {
            this.c--;
        }

        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.w -= 0.03F;
        if (this.o.c(new cw(this)).o() == ayc.i) {
            this.w = 0.2F;
            this.v = (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F;
            this.x = (this.Z.nextFloat() - this.Z.nextFloat()) * 0.2F;
            this.a("random.fizz", (float)0.4F, 2.0F + this.Z.nextFloat() * 0.4F);
        }

        this.j(this.s, (this.C.b + this.C.e) / 2.0, this.u);
        double var1 = 8.0;
        if (this.g < this.a - 20 + this.A() % 100) {
            if (this.f == null || this.f.f(this) > var1 * var1) {
                this.f = this.o.a(this, var1);
            }

            this.g = this.a;
        }

        if (this.f != null) {
            double var3 = (this.f.s - this.s) / var1;
            double var5 = (this.f.t + this.f.h() - this.t) / var1;
            double var7 = (this.f.u - this.u) / var1;
            double var9 = Math.sqrt(var3 * var3 + var5 * var5 + var7 * var7);
            double var11 = 1.0 - var9;
            if (var11 > 0.0) {
                var11 *= var11;
                this.v += var3 / var9 * var11 * 0.1;
                this.w += var5 / var9 * var11 * 0.1;
                this.x += var7 / var9 * var11 * 0.1;
            }
        }

        this.d(this.v, this.w, this.x);
        float var13 = 0.98F;
        if (this.D) {
            var13 = this.o.c(new cw(py.c(this.s), py.c(this.C.b) - 1, py.c(this.u))).K * 0.98F;
        }

        this.v *= var13;
        this.w *= 0.98F;
        this.x *= var13;
        if (this.D) {
            this.w *= -0.9F;
        }

        this.a++;
        this.b++;
        if (this.b >= 6000) {
            this.E();
        }
    }

    @Override
    public boolean Q() {
        return this.o.a(this.C, ayc.h, this);
    }

    @Override
    protected void f(int var1) {
        this.a(ri.a, var1);
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        this.T();
        this.d = (int)(this.d - var2);
        if (this.d <= 0) {
            this.E();
        }

        return false;
    }

    @Override
    public void b(ea var1) {
        var1.a("Health", (short)((byte)this.d));
        var1.a("Age", (short)this.b);
        var1.a("Value", (short)this.e);
    }

    @Override
    public void a(ea var1) {
        this.d = var1.e("Health") & 255;
        this.b = var1.e("Age");
        this.e = var1.e("Value");
    }

    @Override
    public void b_(zh var1) {
        if (!this.o.C) {
            if (this.c == 0 && var1.bt == 0) {
                var1.bt = 2;
                this.o.a((ru)var1, "random.orb", 0.1F, 0.5F * ((this.Z.nextFloat() - this.Z.nextFloat()) * 0.7F + 1.8F));
                var1.a(this, 1);
                var1.v(this.e);
                this.E();
            }
        }
    }

    public int e() {
        return this.e;
    }

    @Environment(EnvType.CLIENT)
    public int f() {
        if (this.e >= 2477) {
            return 10;
        } else if (this.e >= 1237) {
            return 9;
        } else if (this.e >= 617) {
            return 8;
        } else if (this.e >= 307) {
            return 7;
        } else if (this.e >= 149) {
            return 6;
        } else if (this.e >= 73) {
            return 5;
        } else if (this.e >= 37) {
            return 4;
        } else if (this.e >= 17) {
            return 3;
        } else if (this.e >= 7) {
            return 2;
        } else {
            return this.e >= 3 ? 1 : 0;
        }
    }

    public static int a(int var0) {
        if (var0 >= 2477) {
            return 2477;
        } else if (var0 >= 1237) {
            return 1237;
        } else if (var0 >= 617) {
            return 617;
        } else if (var0 >= 307) {
            return 307;
        } else if (var0 >= 149) {
            return 149;
        } else if (var0 >= 73) {
            return 73;
        } else if (var0 >= 37) {
            return 37;
        } else if (var0 >= 17) {
            return 17;
        } else if (var0 >= 7) {
            return 7;
        } else {
            return var0 >= 3 ? 3 : 1;
        }
    }

    @Override
    public boolean aw() {
        return false;
    }
}

