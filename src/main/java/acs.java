public class acs extends adm {
    private ayc a;

    public acs(ayc var1) {
        this.a = var1;
        this.a(ace.d);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 != de.b) {
            return false;
        }

        var4 = var4.a(var5);
        aju var9 = this.a == ayc.d ? ajz.ao : ajz.av;
        if (!var2.a(var4, var5, var1) || !var2.a(var4.a(), var5, var1)) {
            return false;
        }

        if (!var9.b(var3, var4)) {
            return false;
        }

        a(var3, var4, de.a(var2.y), var9);
        var1.b--;
        return true;
    }

    public static void a(ahn var0, cw var1, de var2, aju var3) {
        cw var4 = var1.a(var2.d());
        cw var5 = var1.a(var2.e());
        int var6 = (var0.c(var5).r() ? 1 : 0) + (var0.c(var5.a()).r() ? 1 : 0);
        int var7 = (var0.c(var4).r() ? 1 : 0) + (var0.c(var4.a()).r() ? 1 : 0);
        boolean var8 = var0.c(var5) == var3 || var0.c(var5.a()) == var3;
        boolean var9 = var0.c(var4) == var3 || var0.c(var4.a()) == var3;
        boolean var10 = false;
        if (var8 && !var9 || var7 > var6) {
            var10 = true;
        }

        cw var11 = var1.a();
        var0.d(var1, var3, ale.d(var2), 2);
        var0.d(var11, var3, 8 | (var10 ? 1 : 0), 2);
        var0.d(var1, var3);
        var0.d(var11, var3);
    }
}

