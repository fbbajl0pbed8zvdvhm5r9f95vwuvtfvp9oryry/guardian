public class adb extends adm {
    public adb() {
        this.a(ace.f);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var3.C) {
            return true;
        }

        var4 = var4.a(var5);
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (var3.c(var4).o() == ayc.a) {
            var3.a(var4.n() + 0.5, var4.o() + 0.5, var4.p() + 0.5, "fire.ignite", 1.0F, g.nextFloat() * 0.4F + 0.8F);
            var3.b(var4, ajz.ab);
        }

        if (!var2.bE.d) {
            var1.b--;
        }

        return true;
    }
}

