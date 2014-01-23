public class uu extends uq {
    private final wm c;

    public uu(wm var1, double var2) {
        super(var1, var2, 8);
        this.c = var1;
    }

    @Override
    public boolean a() {
        return this.c.ca() && !this.c.cb() && super.a();
    }

    @Override
    public boolean b() {
        return super.b();
    }

    @Override
    public void c() {
        super.c();
        this.c.cd().a(false);
    }

    @Override
    public void d() {
        super.d();
        this.c.k(false);
    }

    @Override
    public void e() {
        super.e();
        this.c.cd().a(false);
        if (!this.f()) {
            this.c.k(false);
        } else if (!this.c.cb()) {
            this.c.k(true);
        }
    }

    @Override
    protected boolean a(ahn var1, cw var2) {
        if (!var1.d(var2.a())) {
            return false;
        }

        aju var3 = var1.c(var2);
        int var4 = var1.g(var2);
        if (var3 == ajz.ae) {
            apu var5 = (apu)var1.r(var2);
            if (var5.l < 1) {
                return true;
            }
        } else {
            if (var3 == ajz.am) {
                return true;
            }

            if (var3 == ajz.C && !ajt.b(var4)) {
                return true;
            }
        }

        return false;
    }
}

