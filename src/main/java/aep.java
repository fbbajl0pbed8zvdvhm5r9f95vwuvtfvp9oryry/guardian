import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aep extends adm {
    @Environment(EnvType.CLIENT)
    private qu a;

    public aep() {
        this.a(true);
        this.a(ace.f);
    }

    @Override
    public String n(ado var1) {
        String var2 = ("" + dw.a(this.a() + ".name")).trim();
        String var3 = sc.b(var1.k());
        if (var3 != null) {
            var2 = var2 + " " + dw.a("entity." + var3 + ".name");
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        sd var3 = (sd)sc.a.get(var1.k());
        if (var3 != null) {
            return var2 == 0 ? var3.b : var3.c;
        } else {
            return 16777215;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(int var1, int var2) {
        return var2 > 0 ? this.a : super.a(var1, var2);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (var3.C) {
            return true;
        }

        aju var9 = var3.c(var4);
        var4 = var4.a(var5);
        double var10 = 0.0;
        if (var5 == de.b && var9.b() == 11) {
            var10 = 0.5;
        }

        ru var12 = a(var3, var1.k(), var4.n() + 0.5, var4.o() + var10, var4.p() + 0.5);
        if (var12 != null) {
            if (var12 instanceof sr && var1.u()) {
                ((ss)var12).a(var1.s());
            }

            if (!var2.bE.d) {
                var1.b--;
            }
        }

        return true;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (var2.C) {
            return var1;
        }

        bbe var4 = this.a(var2, var3, true);
        if (var4 == null) {
            return var1;
        }

        if (var4.a == bbf.b) {
            cw var5 = var4.a();
            if (!var2.a(var3, var5)) {
                return var1;
            }

            if (!var3.a(var5, var4.b, var1)) {
                return var1;
            }

            if (var2.c(var5) instanceof amo) {
                ru var6 = a(var2, var1.k(), var5.n() + 0.5, var5.o() + 0.5, var5.p() + 0.5);
                if (var6 != null) {
                    if (var6 instanceof sr && var1.u()) {
                        ((ss)var6).a(var1.s());
                    }

                    if (!var3.bE.d) {
                        var1.b--;
                    }
                }
            }
        }

        return var1;
    }

    public static ru a(ahn var0, int var1, double var2, double var4, double var6) {
        if (!sc.a.containsKey(var1)) {
            return null;
        }

        ru var8 = null;

        for (int var9 = 0; var9 < 1; var9++) {
            var8 = sc.a(var1, var0);
            if (var8 != null && var8 instanceof sr) {
                ss var10 = (ss)var8;
                var8.b(var2, var4, var6, py.g(var0.r.nextFloat() * 360.0F), 0.0F);
                var10.aO = var10.y;
                var10.aM = var10.y;
                var10.a((su)null);
                var0.d(var8);
                var10.t();
            }
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (sd var5 : sc.a.values()) {
            var3.add(new ado(var1, 1, var5.a));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.a = var1.a(this.w() + "_overlay");
    }
}

