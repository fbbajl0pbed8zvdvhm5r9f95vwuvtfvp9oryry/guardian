public class va extends ue {
    private sz a;
    private double b;
    private double c;
    private double d;
    private double e;

    public va(sz var1, double var2) {
        this.a = var1;
        this.e = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (this.a.aP() >= 100) {
            return false;
        }

        if (this.a.aK().nextInt(120) != 0) {
            return false;
        }

        bbg var1 = vw.a(this.a, 10, 7);
        if (var1 == null) {
            return false;
        }

        this.b = var1.a;
        this.c = var1.b;
        this.d = var1.c;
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

