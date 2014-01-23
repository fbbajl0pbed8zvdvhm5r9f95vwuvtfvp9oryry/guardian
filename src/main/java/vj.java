public class vj extends ue {
    private yw a;

    public vj(yw var1) {
        this.a = var1;
        this.a(5);
    }

    @Override
    public boolean a() {
        if (!this.a.aa()) {
            return false;
        } else if (this.a.P()) {
            return false;
        } else if (!this.a.D) {
            return false;
        } else if (this.a.H) {
            return false;
        } else {
            zh var1 = this.a.n_();
            if (var1 == null) {
                return false;
            } else {
                return this.a.f(var1) > 16.0 ? false : var1.bo instanceof aac;
            }
        }
    }

    @Override
    public void c() {
        this.a.o().h();
    }

    @Override
    public void d() {
        this.a.a_((zh)null);
    }
}

