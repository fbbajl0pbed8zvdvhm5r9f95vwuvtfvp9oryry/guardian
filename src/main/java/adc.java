import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class adc extends adm {
    @Environment(EnvType.CLIENT)
    private qu a;

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(int var1, int var2) {
        return var2 > 0 ? this.a : super.a(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        if (var2 != 1) {
            return super.a(var1, var2);
        }

        ep var3 = a(var1, "Colors");
        if (var3 != null && var3 instanceof eg) {
            eg var4 = (eg)var3;
            int[] var5 = var4.c();
            if (var5.length == 1) {
                return var5[0];
            }

            int var6 = 0;
            int var7 = 0;
            int var8 = 0;

            for (int var12 : var5) {
                var6 += (var12 & 0xFF0000) >> 16;
                var7 += (var12 & 0xFF00) >> 8;
                var8 += (var12 & 0xFF) >> 0;
            }

            var6 /= var5.length;
            var7 /= var5.length;
            var8 /= var5.length;
            return var6 << 16 | var7 << 8 | var8;
        } else {
            return 9079434;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public static ep a(ado var0, String var1) {
        if (var0.p()) {
            ea var2 = var0.q().m("Explosion");
            if (var2 != null) {
                return var2.a(var1);
            }
        }

        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        if (var1.p()) {
            ea var5 = var1.q().m("Explosion");
            if (var5 != null) {
                a(var5, var3);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public static void a(ea var0, List var1) {
        byte var2 = var0.d("Type");
        if (var2 >= 0 && var2 <= 4) {
            var1.add(dw.a("item.fireworksCharge.type." + var2).trim());
        } else {
            var1.add(dw.a("item.fireworksCharge.type").trim());
        }

        int[] var3 = var0.l("Colors");
        if (var3.length > 0) {
            boolean var4 = true;
            String var5 = "";

            for (int var9 : var3) {
                if (!var4) {
                    var5 = var5 + ", ";
                }

                var4 = false;
                boolean var10 = false;

                for (int var11 = 0; var11 < 16; var11++) {
                    if (var9 == acu.c[var11]) {
                        var10 = true;
                        var5 = var5 + dw.a("item.fireworksCharge." + acu.a[var11]);
                        break;
                    }
                }

                if (!var10) {
                    var5 = var5 + dw.a("item.fireworksCharge.customColor");
                }
            }

            var1.add(var5);
        }

        int[] var13 = var0.l("FadeColors");
        if (var13.length > 0) {
            boolean var14 = true;
            String var16 = dw.a("item.fireworksCharge.fadeTo") + " ";

            for (int var21 : var13) {
                if (!var14) {
                    var16 = var16 + ", ";
                }

                var14 = false;
                boolean var22 = false;

                for (int var12 = 0; var12 < 16; var12++) {
                    if (var21 == acu.c[var12]) {
                        var22 = true;
                        var16 = var16 + dw.a("item.fireworksCharge." + acu.a[var12]);
                        break;
                    }
                }

                if (!var22) {
                    var16 = var16 + dw.a("item.fireworksCharge.customColor");
                }
            }

            var1.add(var16);
        }

        boolean var15 = var0.n("Trail");
        if (var15) {
            var1.add(dw.a("item.fireworksCharge.trail"));
        }

        boolean var17 = var0.n("Flicker");
        if (var17) {
            var1.add(dw.a("item.fireworksCharge.flicker"));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        super.a(var1);
        this.a = var1.a(this.w() + "_overlay");
    }
}

