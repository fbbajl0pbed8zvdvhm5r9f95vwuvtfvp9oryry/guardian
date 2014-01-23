public class anb extends ajo {
    public anb() {
        super(ayc.d);
        this.a(ace.d);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3) {
        boolean var4 = var1.y(var2);
        aql var5 = (aql)var1.r(var2);
        if (var5 != null && var5.f != var4) {
            if (var4) {
                var5.a(var1, var2);
            }

            var5.f = var4;
        }
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        if (var1.C) {
            return true;
        }

        aql var8 = (aql)var1.r(var2);
        if (var8 != null) {
            var8.a();
            var8.a(var1, var2);
        }

        return true;
    }

    @Override
    public void a(ahn var1, cw var2, zh var3) {
        if (!var1.C) {
            aql var4 = (aql)var1.r(var2);
            if (var4 != null) {
                var4.a(var1, var2);
            }
        }
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aql();
    }

    @Override
    public boolean a(ahn var1, cw var2, int var3, int var4) {
        float var5 = (float)Math.pow(2.0, (var4 - 12) / 12.0);
        String var6 = "harp";
        if (var3 == 1) {
            var6 = "bd";
        }

        if (var3 == 2) {
            var6 = "snare";
        }

        if (var3 == 3) {
            var6 = "hat";
        }

        if (var3 == 4) {
            var6 = "bassattack";
        }

        var1.a(var2.n() + 0.5, var2.o() + 0.5, var2.p() + 0.5, "note." + var6, 3.0F, var5);
        var1.a("note", var2.n() + 0.5, var2.o() + 1.2, var2.p() + 0.5, var4 / 24.0, 0.0, 0.0);
        return true;
    }
}

