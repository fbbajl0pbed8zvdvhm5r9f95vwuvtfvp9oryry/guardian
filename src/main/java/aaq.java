public class aaq extends aac {
    private qq a;

    public aaq(qq var1, qq var2) {
        this.a = var2;

        for (int var3 = 0; var3 < 3; var3++) {
            for (int var4 = 0; var4 < 3; var4++) {
                this.a(new abk(var2, var4 + var3 * 3, 62 + var4 * 18, 17 + var3 * 18));
            }
        }

        for (int var5 = 0; var5 < 3; var5++) {
            for (int var7 = 0; var7 < 9; var7++) {
                this.a(new abk(var1, var7 + var5 * 9 + 9, 8 + var7 * 18, 84 + var5 * 18));
            }
        }

        for (int var6 = 0; var6 < 9; var6++) {
            this.a(new abk(var1, var6, 8 + var6 * 18, 142));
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
            if (var2 < 9) {
                if (!this.a(var5, 9, 45, true)) {
                    return null;
                }
            } else if (!this.a(var5, 0, 9, false)) {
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
}

