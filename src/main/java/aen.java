public class aen extends abp {
    public aen(aju var1, aju var2) {
        super(var1, var2);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var1.b == 0) {
            return false;
        }

        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        aju var9 = var3.c(var4);
        if (var9 == ajz.aC) {
            int var10 = var3.g(var4);
            int var11 = var10 & 7;
            if (var11 <= 6 && var3.b(this.a.a(var3, var4)) && var3.a(var4, var11 + 1 | var10 & -8, 2)) {
                var3.a(var4.n() + 0.5F, var4.o() + 0.5F, var4.p() + 0.5F, this.a.H.b(), (this.a.H.c() + 1.0F) / 2.0F, this.a.H.d() * 0.8F);
                var1.b--;
                return true;
            }
        }

        return super.a(var1, var2, var3, var4, var5, var6, var7, var8);
    }
}

