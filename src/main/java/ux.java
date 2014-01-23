public class ux extends ue {
    private sz a;
    private double b;
    private double c;
    private double d;
    private double e;

    public ux(sz var1, double var2) {
        this.a = var1;
        this.b = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (this.a.aL() == null && !this.a.am()) {
            return false;
        }

        bbg var1 = vw.a(this.a, 5, 4);
        if (var1 == null) {
            return false;
        }

        this.c = var1.a;
        this.d = var1.b;
        this.e = var1.c;
        return true;
    }

    @Override
    public void c() {
        this.a.o().a(this.c, this.d, this.e, this.b);
    }

    @Override
    public boolean b() {
        return !this.a.o().g();
    }
}

