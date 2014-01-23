public class abt extends adm {
    private aju a;

    public abt(aju var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        aju var9 = var3.c(var4);
        if (var9 == ajz.aC && (var3.g(var4) & 7) < 1) {
            var5 = de.b;
        } else if (var9 != ajz.bd && var9 != ajz.H && var9 != ajz.I) {
            var4 = var4.a(var5);
        }

        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (var1.b == 0) {
            return false;
        }

        if (var3.a(this.a, var4, false, var5, null, var1)) {
            int var10 = this.a.a(var3, var4, var5, var6, var7, var8, 0);
            if (var3.d(var4, this.a, var10, 3)) {
                if (var3.c(var4) == this.a) {
                    this.a.a(var3, var4, var2, var1);
                    this.a.d(var3, var4, var10);
                }

                var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.a.H.b(), (this.a.H.c() + 1.0F) / 2.0F, this.a.H.d() * 0.8F);
                var1.b--;
            }
        }

        return true;
    }
}

