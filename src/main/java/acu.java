import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class acu extends adm {
    public static final String[] a = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
    };
    public static final String[] b = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    };
    public static final int[] c = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };
    @Environment(EnvType.CLIENT)
    private qu[] d;

    public acu() {
        this.a(true);
        this.f(0);
        this.a(ace.l);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        int var2 = py.a(var1, 0, 15);
        return this.d[var2];
    }

    @Override
    public String a(ado var1) {
        int var2 = py.a(var1.k(), 0, 15);
        return super.a() + "." + a[var2];
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        if (!var2.a(var4, var5, var1)) {
            return false;
        }

        if (var1.k() == 15) {
            if (a(var1, var3, var4)) {
                if (!var3.C) {
                    var3.b(2005, var4, 0);
                }

                return true;
            }
        } else if (var1.k() == 3) {
            aju var9 = var3.c(var4);
            int var10 = var3.g(var4);
            if (var9 == ajz.r && amp.c(var10) == 3) {
                if (var5 == de.a) {
                    return false;
                }

                if (var5 == de.b) {
                    return false;
                }

                var4 = var4.a(var5);
                if (var3.d(var4)) {
                    int var11 = ajz.by.a(var3, var4, var5, var6, var7, var8, 0);
                    var3.d(var4, ajz.by, var11, 2);
                    if (!var2.bE.d) {
                        var1.b--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    public static boolean a(ado var0, ahn var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var3 instanceof aka) {
            aka var4 = (aka)var3;
            if (var4.a(var1, var2, var1.C)) {
                if (!var1.C) {
                    if (var4.a(var1, var1.r, var2)) {
                        var4.b(var1, var1.r, var2);
                    }

                    var0.b--;
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean a(ado var1, zh var2, sr var3) {
        if (var3 instanceof wo) {
            wo var4 = (wo)var3;
            int var5 = ako.b(var1.k());
            if (!var4.cb() && var4.ca() != var5) {
                var4.r(var5);
                var1.b--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static void a(ahn var0, cw var1, int var2) {
        if (var2 == 0) {
            var2 = 15;
        }

        aju var3 = var0.c(var1);
        if (var3.o() != ayc.a) {
            var3.a((ahw)var0, var1);

            for (int var4 = 0; var4 < var2; var4++) {
                double var5 = g.nextGaussian() * 0.02;
                double var7 = g.nextGaussian() * 0.02;
                double var9 = g.nextGaussian() * 0.02;
                var0.a("happyVillager", var1.n() + g.nextFloat(), var1.o() + g.nextFloat() * var3.A(), var1.p() + g.nextFloat(), var5, var7, var9);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ado(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.d = new qu[b.length];

        for (int var2 = 0; var2 < b.length; var2++) {
            this.d[var2] = var1.a(this.w() + "_" + b[var2]);
        }
    }
}

