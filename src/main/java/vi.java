public class vi extends ue {
    private sz a;
    private double b;
    private double c;
    private double d;
    private double e;
    private double f;
    private double g;
    private zh h;
    private int i;
    private boolean j;
    private adm k;
    private boolean l;
    private boolean m;

    public vi(sz var1, double var2, adm var4, boolean var5) {
        this.a = var1;
        this.b = var2;
        this.k = var4;
        this.l = var5;
        this.a(3);
    }

    @Override
    public boolean a() {
        if (this.i > 0) {
            this.i--;
            return false;
        }

        this.h = this.a.o.a(this.a, 10.0);
        if (this.h == null) {
            return false;
        }

        ado var1 = this.h.bG();
        return var1 == null ? false : var1.b() == this.k;
    }

    @Override
    public boolean b() {
        if (this.l) {
            if (this.a.f(this.h) < 36.0) {
                if (this.h.e(this.c, this.d, this.e) > 0.010000000000000002) {
                    return false;
                }

                if (Math.abs(this.h.z - this.f) > 5.0 || Math.abs(this.h.y - this.g) > 5.0) {
                    return false;
                }
            } else {
                this.c = this.h.s;
                this.d = this.h.t;
                this.e = this.h.u;
            }

            this.f = this.h.z;
            this.g = this.h.y;
        }

        return this.a();
    }

    @Override
    public void c() {
        this.c = this.h.s;
        this.d = this.h.t;
        this.e = this.h.u;
        this.j = true;
        this.m = this.a.o().a();
        this.a.o().a(false);
    }

    @Override
    public void d() {
        this.h = null;
        this.a.o().h();
        this.i = 100;
        this.j = false;
        this.a.o().a(this.m);
    }

    @Override
    public void e() {
        this.a.l().a(this.h, 30.0F, this.a.z());
        if (this.a.f(this.h) < 6.25) {
            this.a.o().h();
        } else {
            this.a.o().a(this.h, this.b);
        }
    }

    public boolean f() {
        return this.j;
    }
}

