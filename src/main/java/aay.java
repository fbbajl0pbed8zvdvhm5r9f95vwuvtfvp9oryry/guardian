public class aay extends aac {
    private qq a;
    private wh f;

    public aay(qq var1, qq var2, wh var3) {
        this.a = var2;
        this.f = var3;
        byte var4 = 3;
        var2.g();
        int var5 = (var4 - 4) * 18;
        this.a(new aaz(this, var2, 0, 8, 18));
        this.a(new aba(this, var2, 1, 8, 36, var3));
        if (var3.cl()) {
            for (int var6 = 0; var6 < var4; var6++) {
                for (int var7 = 0; var7 < 5; var7++) {
                    this.a(new abk(var2, 2 + var7 + var6 * 5, 80 + var7 * 18, 18 + var6 * 18));
                }
            }
        }

        for (int var8 = 0; var8 < 3; var8++) {
            for (int var10 = 0; var10 < 9; var10++) {
                this.a(new abk(var1, var10 + var8 * 9 + 9, 8 + var10 * 18, 102 + var8 * 18 + var5));
            }
        }

        for (int var9 = 0; var9 < 9; var9++) {
            this.a(new abk(var1, var9, 8 + var9 * 18, 160 + var5));
        }
    }

    @Override
    public boolean a(zh var1) {
        return this.a.a(var1) && this.f.aa() && this.f.e(var1) < 8.0F;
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
            } else if (this.a(1).a(var5) && !this.a(1).e()) {
                if (!this.a(var5, 1, 2, false)) {
                    return null;
                }
            } else if (this.a(0).a(var5)) {
                if (!this.a(var5, 0, 1, false)) {
                    return null;
                }
            } else if (this.a.k_() <= 2 || !this.a(var5, 2, this.a.k_(), false)) {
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

