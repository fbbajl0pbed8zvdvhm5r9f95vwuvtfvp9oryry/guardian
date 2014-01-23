final class lk extends cz {
    private boolean b = true;

    @Override
    protected ado b(cx var1, ado var2) {
        ahn var3 = var1.i();
        de var4 = ald.b(var1.f());
        cw var5 = var1.d().a(var4);
        aog var6 = (aog)ajz.bP;
        if (!var3.d(var5) || !var6.b(var3, var5, var2)) {
            this.b = false;
        } else if (!var3.C) {
            var3.d(var5, var6, de.b.a(), 3);
            app var7 = var3.r(var5);
            if (var7 != null && var7 instanceof aqn) {
                String var8 = "";
                if (var2.p() && var2.q().b("SkullOwner", 8)) {
                    var8 = var2.q().j("SkullOwner");
                }

                ((aqn)var7).a(var2.k(), var8);
                ((aqn)var7).a(var4.c().b() * 4);
                ((aog)ajz.bP).a(var3, var5, (aqn)var7);
            }

            var2.b--;
        }

        return var2;
    }

    @Override
    protected void a(cx var1) {
        if (this.b) {
            var1.i().b(1000, var1.d(), 0);
        } else {
            var1.i().b(1001, var1.d(), 0);
        }
    }
}

