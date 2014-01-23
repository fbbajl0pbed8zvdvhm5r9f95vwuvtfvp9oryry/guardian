public class us extends ue {
    private sz a;
    private sr b;
    private double c;
    private double d;
    private double e;
    private double f;
    private float g;

    public us(sz var1, double var2, float var4) {
        this.a = var1;
        this.f = var2;
        this.g = var4;
        this.a(1);
    }

    @Override
    public boolean a() {
        this.b = this.a.q();
        if (this.b == null) {
            return false;
        }

        if (this.b.f(this.a) > this.g * this.g) {
            return false;
        }

        bbg var1 = vw.a(this.a, 16, 7, new bbg(this.b.s, this.b.t, this.b.u));
        if (var1 == null) {
            return false;
        }

        this.c = var1.a;
        this.d = var1.b;
        this.e = var1.c;
        return true;
    }

    @Override
    public boolean b() {
        return !this.a.o().g() && this.b.aa() && this.b.f(this.a) < this.g * this.g;
    }

    @Override
    public void d() {
        this.b = null;
    }

    @Override
    public void c() {
        this.a.o().a(this.c, this.d, this.e, this.f);
    }
}

