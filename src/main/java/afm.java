public class afm extends afr {
    public afm() {
        super(
            3,
            3,
            new ado[]{
                new ado(adp.aF),
                new ado(adp.aF),
                new ado(adp.aF),
                new ado(adp.aF),
                new ado(adp.aY, 0, 32767),
                new ado(adp.aF),
                new ado(adp.aF),
                new ado(adp.aF),
                new ado(adp.aF)
            },
            new ado(adp.bJ, 0, 0)
        );
    }

    @Override
    public boolean a(aao var1, ahn var2) {
        if (!super.a(var1, var2)) {
            return false;
        }

        ado var3 = null;

        for (int var4 = 0; var4 < var1.k_() && var3 == null; var4++) {
            ado var5 = var1.a(var4);
            if (var5 != null && var5.b() == adp.aY) {
                var3 = var5;
            }
        }

        if (var3 == null) {
            return false;
        }

        azr var6 = adp.aY.a(var3, var2);
        return var6 == null ? false : var6.d < 4;
    }

    @Override
    public ado a(aao var1) {
        ado var2 = null;

        for (int var3 = 0; var3 < var1.k_() && var2 == null; var3++) {
            ado var4 = var1.a(var3);
            if (var4 != null && var4.b() == adp.aY) {
                var2 = var4;
            }
        }

        var2 = var2.m();
        var2.b = 1;
        if (var2.q() == null) {
            var2.d(new ea());
        }

        var2.q().a("map_is_scaling", true);
        return var2;
    }
}

