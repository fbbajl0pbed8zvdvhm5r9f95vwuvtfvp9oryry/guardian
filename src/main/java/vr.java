public class vr extends vt {
    tc a;
    sr b;
    private int e;

    public vr(tc var1) {
        super(var1, false);
        this.a = var1;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (!this.a.ca()) {
            return false;
        }

        sr var1 = this.a.cc();
        if (var1 == null) {
            return false;
        }

        this.b = var1.aL();
        int var2 = var1.aM();
        return var2 != this.e && this.a(this.b, false) && this.a.a(this.b, var1);
    }

    @Override
    public void c() {
        this.c.d(this.b);
        sr var1 = this.a.cc();
        if (var1 != null) {
            this.e = var1.aM();
        }

        super.c();
    }
}

