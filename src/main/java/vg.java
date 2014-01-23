public class vg extends ue {
    ya a;
    sr b;

    public vg(ya var1) {
        this.a = var1;
        this.a(1);
    }

    @Override
    public boolean a() {
        sr var1 = this.a.q();
        return this.a.cc() > 0 || var1 != null && this.a.f(var1) < 9.0;
    }

    @Override
    public void c() {
        this.a.o().h();
        this.b = this.a.q();
    }

    @Override
    public void d() {
        this.b = null;
    }

    @Override
    public void e() {
        if (this.b == null) {
            this.a.a(-1);
        } else if (this.a.f(this.b) > 49.0) {
            this.a.a(-1);
        } else if (!this.a.p().a(this.b)) {
            this.a.a(-1);
        } else {
            this.a.a(1);
        }
    }
}

