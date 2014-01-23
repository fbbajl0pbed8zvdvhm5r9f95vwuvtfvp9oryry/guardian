public class aev extends adm {
    public aev() {
        this.e(1);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        var3.b(var1);
        return var1;
    }

    @Override
    public boolean s() {
        return true;
    }

    public static boolean a(ea var0) {
        if (var0 == null) {
            return false;
        }

        if (!var0.b("pages", 9)) {
            return false;
        }

        ei var1 = var0.c("pages", 8);

        for (int var2 = 0; var2 < var1.c(); var2++) {
            String var3 = var1.f(var2);
            if (var3 == null) {
                return false;
            }

            if (var3.length() > 256) {
                return false;
            }
        }

        return true;
    }
}

