public class tu extends ue {
    private wu a;
    private zh b;
    private ahn c;
    private float d;
    private int e;

    public tu(wu var1, float var2) {
        this.a = var1;
        this.c = var1.o;
        this.d = var2;
        this.a(2);
    }

    @Override
    public boolean a() {
        this.b = this.c.a(this.a, this.d);
        return this.b == null ? false : this.a(this.b);
    }

    @Override
    public boolean b() {
        if (!this.b.aa()) {
            return false;
        } else {
            return this.a.f((ru)this.b) > this.d * this.d ? false : this.e > 0 && this.a(this.b);
        }
    }

    @Override
    public void c() {
        this.a.m(true);
        this.e = 40 + this.a.aK().nextInt(40);
    }

    @Override
    public void d() {
        this.a.m(false);
        this.b = null;
    }

    @Override
    public void e() {
        this.a.l().a(this.b.s, this.b.t + this.b.h(), this.b.u, 10.0F, this.a.z());
        this.e--;
    }

    private boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 == null) {
            return false;
        } else {
            return !this.a.ca() && var2.b() == adp.aS ? true : this.a.d(var2);
        }
    }
}

