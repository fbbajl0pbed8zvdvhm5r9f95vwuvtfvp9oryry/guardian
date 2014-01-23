public class cz implements dc {
    @Override
    public final ado a(cx var1, ado var2) {
        ado var3 = this.b(var1, var2);
        this.a(var1);
        this.a(var1, ald.b(var1.f()));
        return var3;
    }

    protected ado b(cx var1, ado var2) {
        de var3 = ald.b(var1.f());
        dp var4 = ald.a(var1);
        ado var5 = var2.a(1);
        a(var1.i(), var5, 6, var3, var4);
        return var2;
    }

    public static void a(ahn var0, ado var1, int var2, de var3, dp var4) {
        double var5 = var4.a();
        double var7 = var4.b();
        double var9 = var4.c();
        xj var11 = new xj(var0, var5, var7 - 0.3, var9, var1);
        double var12 = var0.r.nextDouble() * 0.1 + 0.2;
        var11.v = var3.f() * var12;
        var11.w = 0.2F;
        var11.x = var3.h() * var12;
        var11.v = var11.v + var0.r.nextGaussian() * 0.0075F * var2;
        var11.w = var11.w + var0.r.nextGaussian() * 0.0075F * var2;
        var11.x = var11.x + var0.r.nextGaussian() * 0.0075F * var2;
        var0.d(var11);
    }

    protected void a(cx var1) {
        var1.i().b(1000, var1.d(), 0);
    }

    protected void a(cx var1, de var2) {
        var1.i().b(2000, var1.d(), this.a(var2));
    }

    private int a(de var1) {
        return var1.f() + 1 + (var1.h() + 1) * 3;
    }
}

