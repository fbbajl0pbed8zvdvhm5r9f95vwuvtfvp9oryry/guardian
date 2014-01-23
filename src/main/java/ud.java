import java.util.List;

public class ud extends ue {
    we a;
    we b;
    double c;
    private int d;

    public ud(we var1, double var2) {
        this.a = var1;
        this.c = var2;
    }

    @Override
    public boolean a() {
        if (this.a.d() >= 0) {
            return false;
        }

        List var1 = this.a.o.a(this.a.getClass(), this.a.C.b(8.0, 4.0, 8.0));
        we var2 = null;
        double var3 = Double.MAX_VALUE;

        for (we var6 : var1) {
            if (var6.d() >= 0) {
                double var7 = this.a.f(var6);
                if (!(var7 > var3)) {
                    var3 = var7;
                    var2 = var6;
                }
            }
        }

        if (var2 == null) {
            return false;
        }

        if (var3 < 9.0) {
            return false;
        }

        this.b = var2;
        return true;
    }

    @Override
    public boolean b() {
        if (!this.b.aa()) {
            return false;
        }

        double var1 = this.a.f(this.b);
        return !(var1 < 9.0) && !(var1 > 256.0);
    }

    @Override
    public void c() {
        this.d = 0;
    }

    @Override
    public void d() {
        this.b = null;
    }

    @Override
    public void e() {
        if (--this.d <= 0) {
            this.d = 10;
            this.a.o().a(this.b, this.c);
        }
    }
}

