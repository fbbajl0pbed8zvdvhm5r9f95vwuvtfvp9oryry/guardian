public class aek extends adm {
    public aek() {
        this.h = 16;
        this.a(ace.c);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var5 == de.a) {
            return false;
        }

        if (!var3.c(var4).o().a()) {
            return false;
        }

        var4 = var4.a(var5);
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (!ajz.an.b(var3, var4)) {
            return false;
        }

        if (var3.C) {
            return true;
        }

        if (var5 == de.b) {
            int var9 = py.c((var2.y + 180.0F) * 16.0F / 360.0F + 0.5) & 15;
            var3.d(var4, ajz.an, var9, 3);
        } else {
            var3.d(var4, ajz.as, var5.a(), 3);
        }

        var1.b--;
        aqm var11 = (aqm)var3.r(var4);
        if (var11 != null) {
            var2.a(var11);
        }

        return true;
    }
}

