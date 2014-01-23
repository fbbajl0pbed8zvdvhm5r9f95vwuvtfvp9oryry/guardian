public class uc extends ue {
    private tc d;
    private sr e;
    ahn a;
    private double f;
    private vu g;
    private int h;
    float b;
    float c;
    private boolean i;

    public uc(tc var1, double var2, float var4, float var5) {
        this.d = var1;
        this.a = var1.o;
        this.f = var2;
        this.g = var1.o();
        this.c = var4;
        this.b = var5;
        this.a(3);
    }

    @Override
    public boolean a() {
        sr var1 = this.d.cc();
        if (var1 == null) {
            return false;
        }

        if (this.d.cb()) {
            return false;
        }

        if (this.d.f(var1) < this.c * this.c) {
            return false;
        }

        this.e = var1;
        return true;
    }

    @Override
    public boolean b() {
        return !this.g.g() && this.d.f(this.e) > this.b * this.b && !this.d.cb();
    }

    @Override
    public void c() {
        this.h = 0;
        this.i = this.d.o().a();
        this.d.o().a(false);
    }

    @Override
    public void d() {
        this.e = null;
        this.g.h();
        this.d.o().a(this.i);
    }

    @Override
    public void e() {
        this.d.l().a(this.e, 10.0F, this.d.z());
        if (!this.d.cb()) {
            if (--this.h <= 0) {
                this.h = 10;
                if (!this.g.a(this.e, this.f)) {
                    if (!this.d.bO()) {
                        if (!(this.d.f(this.e) < 144.0)) {
                            int var1 = py.c(this.e.s) - 2;
                            int var2 = py.c(this.e.u) - 2;
                            int var3 = py.c(this.e.C.b);

                            for (int var4 = 0; var4 <= 4; var4++) {
                                for (int var5 = 0; var5 <= 4; var5++) {
                                    if ((var4 < 1 || var5 < 1 || var4 > 3 || var5 > 3)
                                        && ahn.a(this.a, new cw(var1 + var4, var3 - 1, var2 + var5))
                                        && !this.a.c(new cw(var1 + var4, var3, var2 + var5)).r()
                                        && !this.a.c(new cw(var1 + var4, var3 + 1, var2 + var5)).r()) {
                                        this.d.b(var1 + var4 + 0.5F, var3, var2 + var5 + 0.5F, this.d.y, this.d.z);
                                        this.g.h();
                                        return;
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

