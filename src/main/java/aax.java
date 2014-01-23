public class aax extends aac {
    private final qq a;

    public aax(zf var1, qq var2) {
        this.a = var2;
        var2.g();
        byte var3 = 51;

        for (int var4 = 0; var4 < var2.k_(); var4++) {
            this.a(new abk(var2, var4, 44 + var4 * 18, 20));
        }

        for (int var6 = 0; var6 < 3; var6++) {
            for (int var5 = 0; var5 < 9; var5++) {
                this.a(new abk(var1, var5 + var6 * 9 + 9, 8 + var5 * 18, var6 * 18 + var3));
            }
        }

        for (int var7 = 0; var7 < 9; var7++) {
            this.a(new abk(var1, var7, 8 + var7 * 18, 58 + var3));
        }
    }

    @Override
    public boolean a(zh var1) {
        return this.a.a(var1);
    }

    @Override
    public ado b(zh var1, int var2) {
        ado var3 = null;
        abk var4 = (abk)this.c.get(var2);
        if (var4 != null && var4.e()) {
            ado var5 = var4.d();
            var3 = var5.m();
            if (var2 < this.a.k_()) {
                if (!this.a(var5, this.a.k_(), this.c.size(), true)) {
                    return null;
                }
            } else if (!this.a(var5, 0, this.a.k_(), false)) {
                return null;
            }

            if (var5.b == 0) {
                var4.c(null);
            } else {
                var4.f();
            }
        }

        return var3;
    }

    @Override
    public void b(zh var1) {
        super.b(var1);
        this.a.l_();
    }
}

