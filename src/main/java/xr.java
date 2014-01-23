public class xr extends xk {
    private int c;
    public double a;
    public double b;

    public xr(ahn var1) {
        super(var1);
    }

    public xr(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public xm r() {
        return xm.c;
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(16, new Byte((byte)0));
    }

    @Override
    public void m_() {
        super.m_();
        if (this.c > 0) {
            this.c--;
        }

        if (this.c <= 0) {
            this.a = this.b = 0.0;
        }

        this.f(this.c > 0);
        if (this.e() && this.Z.nextInt(4) == 0) {
            this.o.a("largesmoke", this.s, this.t + 0.8, this.u, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public void a(ri var1) {
        super.a(var1);
        if (!var1.c()) {
            this.a(new ado(ajz.al, 1), 0.0F);
        }
    }

    @Override
    protected void a(int var1, int var2, int var3, double var4, double var6, aju var8, int var9) {
        super.a(var1, var2, var3, var4, var6, var8, var9);
        double var10 = this.a * this.a + this.b * this.b;
        if (var10 > 1.0E-4 && this.v * this.v + this.x * this.x > 0.001) {
            var10 = py.a(var10);
            this.a /= var10;
            this.b /= var10;
            if (this.a * this.v + this.b * this.x < 0.0) {
                this.a = 0.0;
                this.b = 0.0;
            } else {
                this.a = this.v;
                this.b = this.x;
            }
        }
    }

    @Override
    protected void n() {
        double var1 = this.a * this.a + this.b * this.b;
        if (var1 > 1.0E-4) {
            var1 = py.a(var1);
            this.a /= var1;
            this.b /= var1;
            double var3 = 0.05;
            this.v *= 0.8F;
            this.w *= 0.0;
            this.x *= 0.8F;
            this.v = this.v + this.a * var3;
            this.x = this.x + this.b * var3;
        } else {
            this.v *= 0.98F;
            this.w *= 0.0;
            this.x *= 0.98F;
        }

        super.n();
    }

    @Override
    public boolean c(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.h) {
            if (!var1.bE.d && --var2.b == 0) {
                var1.bm.a(var1.bm.c, null);
            }

            this.c += 3600;
        }

        this.a = this.s - var1.s;
        this.b = this.u - var1.u;
        return true;
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        var1.a("PushX", this.a);
        var1.a("PushZ", this.b);
        var1.a("Fuel", (short)this.c);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        this.a = var1.i("PushX");
        this.b = var1.i("PushZ");
        this.c = var1.e("Fuel");
    }

    protected boolean e() {
        return (this.af.a(16) & 1) != 0;
    }

    protected void f(boolean var1) {
        if (var1) {
            this.af.b(16, (byte)(this.af.a(16) | 1));
        } else {
            this.af.b(16, (byte)(this.af.a(16) & -2));
        }
    }

    @Override
    public aju t() {
        return ajz.am;
    }

    @Override
    public int v() {
        return 2;
    }
}

