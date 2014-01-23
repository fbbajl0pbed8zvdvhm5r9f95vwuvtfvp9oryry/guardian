import java.util.List;

public class uy extends ue {
    private yw a;
    private sr b;
    private double c;
    private int d;

    public uy(yw var1, double var2) {
        this.a = var1;
        this.c = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        if (this.a.d() >= 0) {
            return false;
        }

        if (this.a.aK().nextInt(400) != 0) {
            return false;
        }

        List var1 = this.a.o.a(yw.class, this.a.C.b(6.0, 3.0, 6.0));
        double var2 = Double.MAX_VALUE;

        for (yw var5 : var1) {
            if (var5 != this.a && !var5.cc() && var5.d() < 0) {
                double var6 = var5.f(this.a);
                if (!(var6 > var2)) {
                    var2 = var6;
                    this.b = var5;
                }
            }
        }

        if (this.b == null) {
            bbg var8 = vw.a(this.a, 16, 3);
            if (var8 == null) {
                return false;
            }
        }

        return true;
    }

    @Override
    public boolean b() {
        return this.d > 0;
    }

    @Override
    public void c() {
        if (this.b != null) {
            this.a.j(true);
        }

        this.d = 1000;
    }

    @Override
    public void d() {
        this.a.j(false);
        this.b = null;
    }

    @Override
    public void e() {
        this.d--;
        if (this.b != null) {
            if (this.a.f(this.b) > 4.0) {
                this.a.o().a(this.b, this.c);
            }
        } else if (this.a.o().g()) {
            bbg var1 = vw.a(this.a, 16, 3);
            if (var1 == null) {
                return;
            }

            this.a.o().a(var1.a, var1.b, var1.c, this.c);
        }
    }
}

