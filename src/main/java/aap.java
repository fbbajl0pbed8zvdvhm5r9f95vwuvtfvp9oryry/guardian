public class aap extends aac {
    public aao a = new aao(this, 3, 3);
    public qq f = new abi();
    private ahn g;
    private cw h;

    public aap(zf var1, ahn var2, cw var3) {
        this.g = var2;
        this.h = var3;
        this.a(new abj(var1.d, this.a, this.f, 0, 124, 35));

        for (int var4 = 0; var4 < 3; var4++) {
            for (int var5 = 0; var5 < 3; var5++) {
                this.a(new abk(this.a, var5 + var4 * 3, 30 + var5 * 18, 17 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var8 = 0; var8 < 9; var8++) {
                this.a(new abk(var1, var8 + var6 * 9 + 9, 8 + var8 * 18, 84 + var6 * 18));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.a(new abk(var1, var7, 8 + var7 * 18, 142));
        }

        this.a(this.a);
    }

    @Override
    public void a(qq var1) {
        this.f.a(0, afo.a().a(this.a, this.g));
    }

    @Override
    public void b(zh var1) {
        super.b(var1);
        if (!this.g.C) {
            for (int var2 = 0; var2 < 9; var2++) {
                ado var3 = this.a.b(var2);
                if (var3 != null) {
                    var1.a(var3, false);
                }
            }
        }
    }

    @Override
    public boolean a(zh var1) {
        return this.g.c(this.h) != ajz.ai ? false : !(var1.e(this.h.n() + 0.5, this.h.o() + 0.5, this.h.p() + 0.5) > 64.0);
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if (var2 == 0) {
                if (!this.a(var5, 10, 46, true)) {
                    return null;
                }

                var4.a(var5, var3);
            } else if (var2 >= 10 && var2 < 37) {
                if (!this.a(var5, 37, 46, false)) {
                    return null;
                }
            } else if (var2 >= 37 && var2 < 46) {
                if (!this.a(var5, 10, 37, false)) {
                    return null;
                }
            } else if (!this.a(var5, 10, 46, false)) {
                return null;
            }

            if (var5.b == 0) {
                var4.c(null);
            } else {
                var4.f();
            }

            if (var5.b == var3.b) {
                return null;
            }

            var4.a(var1, var5);
        }

        return var3;
    }

    @Override
    public boolean a(ado var1, abk var2) {
        return var2.d != this.f && super.a(var1, var2);
    }
}

