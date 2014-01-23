public class vf extends ue {
    private tc a;
    private boolean b;

    public vf(tc var1) {
        this.a = var1;
        this.a(5);
    }

    @Override
    public boolean a() {
        if (!this.a.ca()) {
            return false;
        } else if (this.a.P()) {
            return false;
        } else if (!this.a.D) {
            return false;
        } else {
            sr var1 = this.a.cc();
            if (var1 == null) {
                return true;
            } else {
                return this.a.f(var1) < 144.0 && var1.aL() != null ? false : this.b;
            }
        }
    }

    @Override
    public void c() {
        this.a.o().h();
        this.a.k(true);
    }

    @Override
    public void d() {
        this.a.k(false);
    }

    public void a(boolean var1) {
        this.b = var1;
    }
}

