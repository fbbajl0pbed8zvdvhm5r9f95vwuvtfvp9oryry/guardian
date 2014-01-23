public class ut extends ue {
    ahn a;
    ss b;
    sr c;
    int d;

    public ut(ss var1) {
        this.b = var1;
        this.a = var1.o;
        this.a(3);
    }

    @Override
    public boolean a() {
        sr var1 = this.b.q();
        if (var1 == null) {
            return false;
        }

        this.c = var1;
        return true;
    }

    @Override
    public boolean b() {
        if (!this.c.aa()) {
            return false;
        } else {
            return this.b.f(this.c) > 225.0 ? false : !this.b.o().g() || this.a();
        }
    }

    @Override
    public void d() {
        this.c = null;
        this.b.o().h();
    }

    @Override
    public void e() {
        this.b.l().a(this.c, 30.0F, 30.0F);
        double var1 = this.b.M * 2.0F * (this.b.M * 2.0F);
        double var3 = this.b.e(this.c.s, this.c.C.b, this.c.u);
        double var5 = 0.8;
        if (var3 > var1 && var3 < 16.0) {
            var5 = 1.33;
        } else if (var3 < 225.0) {
            var5 = 0.6;
        }

        this.b.o().a(this.c, var5);
        this.d = Math.max(this.d - 1, 0);
        if (!(var3 > var1)) {
            if (this.d <= 0) {
                this.d = 20;
                this.b.o(this.c);
            }
        }
    }
}

