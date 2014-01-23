public class ur extends ue {
    private sz a;
    private double b;
    private double c;
    private double d;
    private double e;

    public ur(sz var1, double var2) {
        this.a = var1;
        this.e = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (this.a.bV()) {
            return false;
        }

        cw var1 = this.a.bW();
        bbg var2 = vw.a(this.a, 16, 7, new bbg(var1.n(), var1.o(), var1.p()));
        if (var2 == null) {
            return false;
        }

        this.b = var2.a;
        this.c = var2.b;
        this.d = var2.c;
        return true;
    }

    @Override
    public boolean b() {
        return !this.a.o().g();
    }

    @Override
    public void c() {
        this.a.o().a(this.b, this.c, this.d, this.e);
    }
}

