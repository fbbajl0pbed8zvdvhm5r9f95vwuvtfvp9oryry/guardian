final class lu extends cz {
    private final cz b = new cz();

    @Override
    public ado b(cx var1, ado var2) {
        de var3 = ald.b(var1.f());
        ahn var4 = var1.i();
        double var5 = var1.a() + var3.f() * 1.125F;
        double var7 = var1.b() + var3.g() * 1.125F;
        double var9 = var1.c() + var3.h() * 1.125F;
        cw var11 = var1.d().a(var3);
        ayc var12 = var4.c(var11).o();
        double var13;
        if (ayc.h.equals(var12)) {
            var13 = 1.0;
        } else {
            if (!ayc.a.equals(var12) || !ayc.h.equals(var4.c(var11.b()).o())) {
                return this.b.a(var1, var2);
            }

            var13 = 0.0;
        }

        xh var15 = new xh(var4, var5, var7 + var13, var9);
        var4.d(var15);
        var2.a(1);
        return var2;
    }

    @Override
    protected void a(cx var1) {
        var1.i().b(1000, var1.d(), 0);
    }
}

