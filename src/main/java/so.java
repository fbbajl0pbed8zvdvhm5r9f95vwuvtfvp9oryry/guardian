import org.apache.commons.lang3.Validate;

public abstract class so extends ru {
    private int e;
    public de a;
    public int b;
    public int c;
    public int d;

    public so(ahn var1) {
        super(var1);
        this.L = 0.0F;
        this.a(0.5F, 0.5F);
    }

    public so(ahn var1, int var2, int var3, int var4) {
        this(var1);
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    protected void c() {
    }

    protected void a(de var1) {
        Validate.notNull(var1);
        Validate.isTrue(var1.j().c());
        this.a = var1;
        this.A = this.y = this.a.b() * 90;
        float var2 = this.f();
        float var3 = this.g();
        float var4 = this.f();
        if (var1 != de.c && var1 != de.d) {
            var2 = 0.5F;
        } else {
            var4 = 0.5F;
            this.y = this.A = this.a.c().b() * 90;
        }

        var2 /= 32.0F;
        var3 /= 32.0F;
        var4 /= 32.0F;
        float var5 = this.b + 0.5F;
        float var6 = this.c + 0.5F;
        float var7 = this.d + 0.5F;
        float var8 = 0.5625F;
        if (var1 == de.c) {
            var7 -= var8;
            var5 -= this.a(this.f());
        } else if (var1 == de.e) {
            var5 -= var8;
            var7 += this.a(this.f());
        } else if (var1 == de.d) {
            var7 += var8;
            var5 += this.a(this.f());
        } else if (var1 == de.f) {
            var5 += var8;
            var7 -= this.a(this.f());
        }

        var6 += this.a(this.g());
        this.b(var5, var6, var7);
        float var9 = -0.03125F;
        this.C = new bbd(var5 - var2 - var9, var6 - var3 - var9, var7 - var4 - var9, var5 + var2 + var9, var6 + var3 + var9, var7 + var4 + var9);
    }

    private float a(int var1) {
        if (var1 == 32) {
            return 0.5F;
        } else {
            return var1 == 64 ? 0.5F : 0.0F;
        }
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        if (this.e++ == 100 && !this.o.C) {
            this.e = 0;
            if (!this.K && !this.e()) {
                this.E();
                this.b((ru)null);
            }
        }
    }

    public boolean e() {
        if (!this.o.a(this, this.C).isEmpty()) {
            return false;
        }

        int var1 = Math.max(1, this.f() / 16);
        int var2 = Math.max(1, this.g() / 16);
        int var3 = this.b;
        int var4 = this.c;
        int var5 = this.d;
        if (this.a == de.c) {
            var3 = py.c(this.s - this.f() / 32.0F);
        } else if (this.a == de.e) {
            var5 = py.c(this.u - this.f() / 32.0F);
        } else if (this.a == de.d) {
            var3 = py.c(this.s - this.f() / 32.0F);
        } else if (this.a == de.f) {
            var5 = py.c(this.u - this.f() / 32.0F);
        }

        var4 = py.c(this.t - this.g() / 32.0F);

        for (int var6 = 0; var6 < var1; var6++) {
            for (int var7 = 0; var7 < var2; var7++) {
                aju var8;
                if (this.a != de.c && this.a != de.d) {
                    var8 = this.o.c(new cw(this.b, var4 + var7, var5 + var6));
                } else {
                    var8 = this.o.c(new cw(var3 + var6, var4 + var7, this.d));
                }

                if (!var8.o().a() && !akz.d(var8)) {
                    return false;
                }
            }
        }

        for (ru var12 : this.o.b(this, this.C)) {
            if (var12 instanceof so) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean U() {
        return true;
    }

    @Override
    public boolean j(ru var1) {
        return var1 instanceof zh ? this.a(ri.a((zh)var1), 0.0F) : false;
    }

    @Override
    public void i(int var1) {
        this.o.Z();
    }

    @Override
    public de aD() {
        return this.a;
    }

    @Override
    public boolean a(ri var1, float var2) {
        if (this.b(var1)) {
            return false;
        }

        if (!this.K && !this.o.C) {
            this.E();
            this.T();
            this.b(var1.j());
        }

        return true;
    }

    @Override
    public void d(double var1, double var3, double var5) {
        if (!this.o.C && !this.K && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.E();
            this.b((ru)null);
        }
    }

    @Override
    public void g(double var1, double var3, double var5) {
        if (!this.o.C && !this.K && var1 * var1 + var3 * var3 + var5 * var5 > 0.0) {
            this.E();
            this.b((ru)null);
        }
    }

    @Override
    public void b(ea var1) {
        var1.a("Direction", (byte)this.a.b());
        var1.a("TileX", this.b);
        var1.a("TileY", this.c);
        var1.a("TileZ", this.d);
    }

    @Override
    public void a(ea var1) {
        de var2 = null;
        if (var1.b("Direction", 99)) {
            var2 = de.b(var1.d("Direction"));
        } else {
            switch (var1.d("Dir")) {
                case 0:
                    var2 = de.c;
                    break;
                case 1:
                    var2 = de.e;
                    break;
                case 2:
                    var2 = de.d;
                    break;
                case 3:
                    var2 = de.f;
            }
        }

        this.b = var1.f("TileX");
        this.c = var1.f("TileY");
        this.d = var1.f("TileZ");
        this.a(var2);
    }

    public abstract int f();

    public abstract int g();

    public abstract void b(ru var1);

    @Override
    protected boolean W() {
        return false;
    }
}

