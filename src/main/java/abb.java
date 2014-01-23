public class abb extends aac {
    public aao a = new aao(this, 2, 2);
    public qq f = new abi();
    public boolean g;
    private final zh h;

    public abb(zf var1, boolean var2, zh var3) {
        this.g = var2;
        this.h = var3;
        this.a(new abj(var1.d, this.a, this.f, 0, 144, 36));

        for (int var4 = 0; var4 < 2; var4++) {
            for (int var5 = 0; var5 < 2; var5++) {
                this.a(new abk(this.a, var5 + var4 * 2, 88 + var5 * 18, 26 + var4 * 18));
            }
        }

        for (int var6 = 0; var6 < 4; var6++) {
            int var9 = var6;
            this.a(new abc(this, var1, var1.k_() - 1 - var6, 8, 8 + var6 * 18, var9));
        }

        for (int var7 = 0; var7 < 3; var7++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.a(new abk(var1, var10 + (var7 + 1) * 9, 8 + var10 * 18, 84 + var7 * 18));
            }
        }

        for (int var8 = 0; var8 < 9; var8++) {
            this.a(new abk(var1, var8, 8 + var8 * 18, 142));
        }

        this.a(this.a);
    }

    @Override
    public void a(qq var1) {
        this.f.a(0, afo.a().a(this.a, this.h.o));
    }

    @Override
    public void b(zh var1) {
        super.b(var1);

        for (int var2 = 0; var2 < 4; var2++) {
            ado var3 = this.a.b(var2);
            if (var3 != null) {
                var1.a(var3, false);
            }
        }

        this.f.a(0, null);
    }

    @Override
    public boolean a(zh var1) {
        return true;
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if (var2 == 0) {
                if (!this.a(var5, 9, 45, true)) {
                    return null;
                }

                var4.a(var5, var3);
            } else if (var2 >= 1 && var2 < 5) {
                if (!this.a(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var2 >= 5 && var2 < 9) {
                if (!this.a(var5, 9, 45, false)) {
                    return null;
                }
            } else if (var3.b() instanceof abm && !((abk)this.c.get(5 + ((abm)var3.b()).b)).e()) {
                int var6 = 5 + ((abm)var3.b()).b;
                if (!this.a(var5, var6, var6 + 1, false)) {
                    return null;
                }
            } else if (var2 >= 9 && var2 < 36) {
                if (!this.a(var5, 36, 45, false)) {
                    return null;
                }
            } else if (var2 >= 36 && var2 < 45) {
                if (!this.a(var5, 9, 36, false)) {
                    return null;
                }
            } else if (!this.a(var5, 9, 45, false)) {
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

