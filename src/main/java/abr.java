public class abr extends adm {
    public abr() {
        this.a(ace.c);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var3.C) {
            return true;
        }

        if (var5 != de.b) {
            return false;
        }

        var4 = var4.a();
        int var9 = py.c(var2.y * 4.0F / 360.0F + 0.5) & 3;
        de var10 = de.b(var9);
        cw var11 = var4.a(var10);
        if (!var2.a(var4, var5, var1) || !var2.a(var11, var5, var1)) {
            return false;
        }

        if (var3.d(var4) && var3.d(var11) && ahn.a(var3, var4.b()) && ahn.a(var3, var11.b())) {
            int var12 = var10.b();
            if (var3.d(var4, ajz.C, var12, 3)) {
                var3.d(var11, ajz.C, var12 | 8, 3);
            }

            var1.b--;
            return true;
        } else {
            return false;
        }
    }
}

