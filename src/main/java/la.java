public abstract class la extends cz {
    @Override
    public ado b(cx var1, ado var2) {
        ahn var3 = var1.i();
        dp var4 = ald.a(var1);
        de var5 = ald.b(var1.f());
        zr var6 = this.a(var3, var4);
        var6.c(var5.f(), var5.g() + 0.1F, var5.h(), this.b(), this.a());
        var3.d((ru)var6);
        var2.a(1);
        return var2;
    }

    @Override
    protected void a(cx var1) {
        var1.i().b(1002, var1.d(), 0);
    }

    protected abstract zr a(ahn var1, dp var2);

    protected float a() {
        return 6.0F;
    }

    protected float b() {
        return 1.1F;
    }
}

