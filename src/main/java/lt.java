import java.util.Random;

final class lt extends cz {
    @Override
    public ado b(cx var1, ado var2) {
        de var3 = ald.b(var1.f());
        dp var4 = ald.a(var1);
        double var5 = var4.a() + var3.f() * 0.3F;
        double var7 = var4.b() + var3.f() * 0.3F;
        double var9 = var4.c() + var3.h() * 0.3F;
        ahn var11 = var1.i();
        Random var12 = var11.r;
        double var13 = var12.nextGaussian() * 0.05 + var3.f();
        double var15 = var12.nextGaussian() * 0.05 + var3.g();
        double var17 = var12.nextGaussian() * 0.05 + var3.h();
        var11.d(new zs(var11, var5, var7, var9, var13, var15, var17));
        var2.a(1);
        return var2;
    }

    @Override
    protected void a(cx var1) {
        var1.i().b(1009, var1.d(), 0);
    }
}

