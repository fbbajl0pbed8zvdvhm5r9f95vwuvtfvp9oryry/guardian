public class vu {
    private ss a;
    private ahn b;
    private azo c;
    private double d;
    private te e;
    private boolean f;
    private int g;
    private int h;
    private bbg i = new bbg(0.0, 0.0, 0.0);
    private boolean j = true;
    private boolean k;
    private boolean l;
    private boolean m;

    public vu(ss var1, ahn var2) {
        this.a = var1;
        this.b = var2;
        this.e = var1.a(yk.b);
    }

    public void a(boolean var1) {
        this.l = var1;
    }

    public boolean a() {
        return this.l;
    }

    public void b(boolean var1) {
        this.k = var1;
    }

    public void c(boolean var1) {
        this.j = var1;
    }

    public boolean c() {
        return this.k;
    }

    public void d(boolean var1) {
        this.f = var1;
    }

    public void a(double var1) {
        this.d = var1;
    }

    public void e(boolean var1) {
        this.m = var1;
    }

    public float d() {
        return (float)this.e.e();
    }

    public azo a(double var1, double var3, double var5) {
        return !this.l() ? null : this.b.a(this.a, new cw(py.c(var1), (int)var3, py.c(var5)), this.d(), this.j, this.k, this.l, this.m);
    }

    public azo a(cw var1) {
        return !this.l() ? null : this.b.a(this.a, var1, this.d(), this.j, this.k, this.l, this.m);
    }

    public boolean a(double var1, double var3, double var5, double var7) {
        azo var9 = this.a(py.c(var1), (int)var3, py.c(var5));
        return this.a(var9, var7);
    }

    public azo a(ru var1) {
        return !this.l() ? null : this.b.a(this.a, var1, this.d(), this.j, this.k, this.l, this.m);
    }

    public boolean a(ru var1, double var2) {
        azo var4 = this.a(var1);
        return var4 != null ? this.a(var4, var2) : false;
    }

    public boolean a(azo var1, double var2) {
        if (var1 == null) {
            this.c = null;
            return false;
        }

        if (!var1.a(this.c)) {
            this.c = var1;
        }

        if (this.f) {
            this.n();
        }

        if (this.c.d() == 0) {
            return false;
        }

        this.d = var2;
        bbg var4 = this.j();
        this.h = this.g;
        this.i = var4;
        return true;
    }

    public azo e() {
        return this.c;
    }

    public void f() {
        this.g++;
        if (!this.g()) {
            if (this.l()) {
                this.i();
            }

            if (!this.g()) {
                bbg var1 = this.c.a(this.a);
                if (var1 != null) {
                    this.a.m().a(var1.a, var1.b, var1.c, this.d);
                }
            }
        }
    }

    private void i() {
        bbg var1 = this.j();
        int var2 = this.c.d();

        for (int var3 = this.c.e(); var3 < this.c.d(); var3++) {
            if (this.c.a(var3).b != (int)var1.b) {
                var2 = var3;
                break;
            }
        }

        float var8 = this.a.M * this.a.M;

        for (int var4 = this.c.e(); var4 < var2; var4++) {
            if (var1.g(this.c.a(this.a, var4)) < var8) {
                this.c.c(var4 + 1);
            }
        }

        int var9 = py.f(this.a.M);
        int var5 = (int)this.a.N + 1;
        int var6 = var9;

        for (int var7 = var2 - 1; var7 >= this.c.e(); var7--) {
            if (this.a(var1, this.c.a(this.a, var7), var9, var5, var6)) {
                this.c.c(var7);
                break;
            }
        }

        if (this.g - this.h > 100) {
            if (var1.g(this.i) < 2.25) {
                this.h();
            }

            this.h = this.g;
            this.i = var1;
        }
    }

    public boolean g() {
        return this.c == null || this.c.b();
    }

    public void h() {
        this.c = null;
    }

    private bbg j() {
        return new bbg(this.a.s, this.k(), this.a.u);
    }

    private int k() {
        if (this.a.P() && this.m) {
            int var1 = (int)this.a.C.b;
            aju var2 = this.b.c(new cw(py.c(this.a.s), var1, py.c(this.a.u)));
            int var3 = 0;

            while (var2 == ajz.i || var2 == ajz.j) {
                var2 = this.b.c(new cw(py.c(this.a.s), ++var1, py.c(this.a.u)));
                if (++var3 > 16) {
                    return (int)this.a.C.b;
                }
            }

            return var1;
        } else {
            return (int)(this.a.C.b + 0.5);
        }
    }

    private boolean l() {
        return this.a.D || this.m && this.m() || this.a.an() && this.a instanceof yr && this.a.m instanceof wf;
    }

    private boolean m() {
        return this.a.P() || this.a.S();
    }

    private void n() {
        if (!this.b.j(new cw(py.c(this.a.s), (int)(this.a.C.b + 0.5), py.c(this.a.u)))) {
            for (int var1 = 0; var1 < this.c.d(); var1++) {
                azn var2 = this.c.a(var1);
                if (this.b.j(new cw(var2.a, var2.b, var2.c))) {
                    this.c.b(var1 - 1);
                    return;
                }
            }
        }
    }

    private boolean a(bbg var1, bbg var2, int var3, int var4, int var5) {
        int var6 = py.c(var1.a);
        int var7 = py.c(var1.c);
        double var8 = var2.a - var1.a;
        double var10 = var2.c - var1.c;
        double var12 = var8 * var8 + var10 * var10;
        if (var12 < 1.0E-8) {
            return false;
        }

        double var14 = 1.0 / Math.sqrt(var12);
        var8 *= var14;
        var10 *= var14;
        var3 += 2;
        var5 += 2;
        if (!this.a(var6, (int)var1.b, var7, var3, var4, var5, var1, var8, var10)) {
            return false;
        }

        var3 -= 2;
        var5 -= 2;
        double var16 = 1.0 / Math.abs(var8);
        double var18 = 1.0 / Math.abs(var10);
        double var20 = var6 * 1 - var1.a;
        double var22 = var7 * 1 - var1.c;
        if (var8 >= 0.0) {
            var20++;
        }

        if (var10 >= 0.0) {
            var22++;
        }

        var20 /= var8;
        var22 /= var10;
        int var24 = var8 < 0.0 ? -1 : 1;
        int var25 = var10 < 0.0 ? -1 : 1;
        int var26 = py.c(var2.a);
        int var27 = py.c(var2.c);
        int var28 = var26 - var6;
        int var29 = var27 - var7;

        while (var28 * var24 > 0 || var29 * var25 > 0) {
            if (var20 < var22) {
                var20 += var16;
                var6 += var24;
                var28 = var26 - var6;
            } else {
                var22 += var18;
                var7 += var25;
                var29 = var27 - var7;
            }

            if (!this.a(var6, (int)var1.b, var7, var3, var4, var5, var1, var8, var10)) {
                return false;
            }
        }

        return true;
    }

    private boolean a(int var1, int var2, int var3, int var4, int var5, int var6, bbg var7, double var8, double var10) {
        int var12 = var1 - var4 / 2;
        int var13 = var3 - var6 / 2;
        if (!this.b(var12, var2, var13, var4, var5, var6, var7, var8, var10)) {
            return false;
        }

        for (int var14 = var12; var14 < var12 + var4; var14++) {
            for (int var15 = var13; var15 < var13 + var6; var15++) {
                double var16 = var14 + 0.5 - var7.a;
                double var18 = var15 + 0.5 - var7.c;
                if (!(var16 * var8 + var18 * var10 < 0.0)) {
                    aju var20 = this.b.c(new cw(var14, var2 - 1, var15));
                    ayc var21 = var20.o();
                    if (var21 == ayc.a) {
                        return false;
                    }

                    if (var21 == ayc.h && !this.a.P()) {
                        return false;
                    }

                    if (var21 == ayc.i) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    private boolean b(int var1, int var2, int var3, int var4, int var5, int var6, bbg var7, double var8, double var10) {
        for (int var12 = var1; var12 < var1 + var4; var12++) {
            for (int var13 = var2; var13 < var2 + var5; var13++) {
                for (int var14 = var3; var14 < var3 + var6; var14++) {
                    double var15 = var12 + 0.5 - var7.a;
                    double var17 = var14 + 0.5 - var7.c;
                    if (!(var15 * var8 + var17 * var10 < 0.0)) {
                        aju var19 = this.b.c(new cw(var12, var13, var14));
                        if (!var19.b((ahw)this.b, new cw(var12, var13, var14))) {
                            return false;
                        }
                    }
                }
            }
        }

        return true;
    }
}

