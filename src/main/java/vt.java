import org.apache.commons.lang3.StringUtils;

public abstract class vt extends ue {
    protected sz c;
    protected boolean d;
    private boolean a;
    private int b;
    private int e;
    private int f;

    public vt(sz var1, boolean var2) {
        this(var1, var2, false);
    }

    public vt(sz var1, boolean var2, boolean var3) {
        this.c = var1;
        this.d = var2;
        this.a = var3;
    }

    @Override
    public boolean b() {
        sr var1 = this.c.q();
        if (var1 == null) {
            return false;
        }

        if (!var1.aa()) {
            return false;
        }

        double var2 = this.f();
        if (this.c.f(var1) > var2 * var2) {
            return false;
        }

        if (this.d) {
            if (this.c.p().a(var1)) {
                this.f = 0;
            } else if (++this.f > 60) {
                return false;
            }
        }

        return !(var1 instanceof np) || !((np)var1).c.d();
    }

    protected double f() {
        te var1 = this.c.a(yk.b);
        return var1 == null ? 16.0 : var1.e();
    }

    @Override
    public void c() {
        this.b = 0;
        this.e = 0;
        this.f = 0;
    }

    @Override
    public void d() {
        this.c.d(null);
    }

    protected boolean a(sr var1, boolean var2) {
        if (var1 == null) {
            return false;
        }

        if (var1 == this.c) {
            return false;
        }

        if (!var1.aa()) {
            return false;
        }

        if (!this.c.a(var1.getClass())) {
            return false;
        }

        if (this.c instanceof sw && StringUtils.isNotEmpty(((sw)this.c).b())) {
            if (var1 instanceof sw && ((sw)this.c).b().equals(((sw)var1).b())) {
                return false;
            }

            if (var1 == ((sw)this.c).i_()) {
                return false;
            }
        } else if (var1 instanceof zh && !var2 && ((zh)var1).bE.a) {
            return false;
        }

        if (!this.c.d(new cw(var1))) {
            return false;
        }

        if (this.d && !this.c.p().a(var1)) {
            return false;
        }

        if (this.a) {
            if (--this.e <= 0) {
                this.b = 0;
            }

            if (this.b == 0) {
                this.b = this.a(var1) ? 1 : 2;
            }

            if (this.b == 2) {
                return false;
            }
        }

        return true;
    }

    private boolean a(sr var1) {
        this.e = 10 + this.c.aK().nextInt(5);
        azo var2 = this.c.o().a(var1);
        if (var2 == null) {
            return false;
        }

        azn var3 = var2.c();
        if (var3 == null) {
            return false;
        }

        int var4 = var3.a - py.c(var1.s);
        int var5 = var3.c - py.c(var1.u);
        return var4 * var4 + var5 * var5 <= 2.25;
    }
}

