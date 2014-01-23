final class lg extends cz {
    private final cz b = new cz();

    @Override
    public ado b(cx var1, ado var2) {
        ahn var3 = var1.i();
        cw var4 = var1.d().a(ald.b(var1.f()));
        ayc var5 = var3.c(var4).o();
        int var6 = var3.g(var4);
        adm var7;
        if (ayc.h.equals(var5) && var6 == 0) {
            var7 = adp.as;
        } else {
            if (!ayc.i.equals(var5) || var6 != 0) {
                return super.b(var1, var2);
            }

            var7 = adp.at;
        }

        var3.h(var4);
        if (--var2.b == 0) {
            var2.a(var7);
            var2.b = 1;
        } else if (((aqa)var1.h()).a(new ado(var7)) < 0) {
            this.b.a(var1, new ado(var7));
        }

        return var2;
    }
}

