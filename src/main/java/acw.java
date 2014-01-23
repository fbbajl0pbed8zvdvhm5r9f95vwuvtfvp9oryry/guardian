public class acw extends acd {
    protected acw() {
        this.a(ace.f);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        ado var4 = new ado(adp.aY, 1, var2.b("map"));
        String var5 = "map_" + var4.k();
        azr var6 = new azr(var5);
        var2.a(var5, var6);
        var6.d = 0;
        int var7 = 128 * (1 << var6.d);
        var6.a = (int)(Math.round(var3.s / var7) * var7);
        var6.b = (int)(Math.round(var3.u / var7) * var7);
        var6.c = (byte)var2.s.r();
        var6.c();
        var1.b--;
        if (var1.b <= 0) {
            return var4;
        }

        if (!var3.bm.a(var4.m())) {
            var3.a(var4, false);
        }

        return var1;
    }
}

