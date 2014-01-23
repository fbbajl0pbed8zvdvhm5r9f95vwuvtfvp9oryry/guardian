public class um extends ue {
    private yw b;
    private yw c;
    private ahn d;
    private int e;
    vy a;

    public um(yw var1) {
        this.b = var1;
        this.d = var1.o;
        this.a(3);
    }

    @Override
    public boolean a() {
        if (this.b.d() != 0) {
            return false;
        }

        if (this.b.aK().nextInt(500) != 0) {
            return false;
        }

        this.a = this.d.ae().a(new cw(this.b), 0);
        if (this.a == null) {
            return false;
        }

        if (this.f() && this.b.k(true)) {
            ru var1 = this.d.a(yw.class, this.b.C.b(8.0, 3.0, 8.0), this.b);
            if (var1 == null) {
                return false;
            }

            this.c = (yw)var1;
            return this.c.d() == 0 && this.c.k(true);
        } else {
            return false;
        }
    }

    @Override
    public void c() {
        this.e = 300;
        this.b.i(true);
    }

    @Override
    public void d() {
        this.a = null;
        this.c = null;
        this.b.i(false);
    }

    @Override
    public boolean b() {
        return this.e >= 0 && this.f() && this.b.d() == 0 && this.b.k(false);
    }

    @Override
    public void e() {
        this.e--;
        this.b.l().a(this.c, 10.0F, 30.0F);
        if (this.b.f(this.c) > 2.25) {
            this.b.o().a(this.c, 0.25);
        } else if (this.e == 0 && this.c.cb()) {
            this.g();
        }

        if (this.b.aK().nextInt(35) == 0) {
            this.d.a(this.b, (byte)12);
        }
    }

    private boolean f() {
        if (!this.a.i()) {
            return false;
        }

        int var1 = (int)(this.a.c() * 0.35);
        return this.a.e() < var1;
    }

    private void g() {
        yw var1 = this.b.b(this.c);
        this.c.b(6000);
        this.b.b(6000);
        this.c.l(false);
        this.b.l(false);
        var1.b(-24000);
        var1.b(this.b.s, this.b.t, this.b.u, 0.0F, 0.0F);
        this.d.d(var1);
        this.d.a(var1, (byte)12);
    }
}

