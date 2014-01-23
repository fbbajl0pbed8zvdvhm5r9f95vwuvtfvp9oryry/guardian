public class adk extends adm {
    private final Class a;

    public adk(Class var1) {
        this.a = var1;
        this.a(ace.c);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 == de.a) {
            return false;
        }

        if (var5 == de.b) {
            return false;
        }

        int var9 = var5.b();
        so var10 = this.a(var3, var4, var9);
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (var10 != null && var10.e()) {
            if (!var3.C) {
                var3.d(var10);
            }

            var1.b--;
        }

        return true;
    }

    private so a(ahn var1, cw var2, int var3) {
        if (this.a == sx.class) {
            return new sx(var1, var2.n(), var2.o(), var2.p(), var3);
        } else {
            return this.a == sp.class ? new sp(var1, var2.n(), var2.o(), var2.p(), var3) : null;
        }
    }
}

