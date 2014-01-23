import java.util.Random;

public class vw {
    private static bbg a = new bbg(0.0, 0.0, 0.0);

    public static bbg a(sz var0, int var1, int var2) {
        return c(var0, var1, var2, null);
    }

    public static bbg a(sz var0, int var1, int var2, bbg var3) {
        a = var3.a(var0.s, var0.t, var0.u);
        return c(var0, var1, var2, a);
    }

    public static bbg b(sz var0, int var1, int var2, bbg var3) {
        a = new bbg(var0.s, var0.t, var0.u).d(var3);
        return c(var0, var1, var2, a);
    }

    private static bbg c(sz var0, int var1, int var2, bbg var3) {
        Random var4 = var0.aK();
        boolean var5 = false;
        int var6 = 0;
        int var7 = 0;
        int var8 = 0;
        float var9 = -99999.0F;
        boolean var10;
        if (var0.bZ()) {
            double var11 = var0.bW().c(py.c(var0.s), py.c(var0.t), py.c(var0.u)) + 4.0;
            double var13 = var0.bX() + var1;
            var10 = var11 < var13 * var13;
        } else {
            var10 = false;
        }

        for (int var17 = 0; var17 < 10; var17++) {
            int var12 = var4.nextInt(2 * var1 + 1) - var1;
            int var19 = var4.nextInt(2 * var2 + 1) - var2;
            int var14 = var4.nextInt(2 * var1 + 1) - var1;
            if (var3 == null || !(var12 * var3.a + var14 * var3.c < 0.0)) {
                if (var0.bZ() && var1 > 1) {
                    cw var15 = var0.bW();
                    if (var0.s > var15.n()) {
                        var12 -= var4.nextInt(var1 / 2);
                    } else {
                        var12 += var4.nextInt(var1 / 2);
                    }

                    if (var0.u > var15.p()) {
                        var14 -= var4.nextInt(var1 / 2);
                    } else {
                        var14 += var4.nextInt(var1 / 2);
                    }
                }

                var12 += py.c(var0.s);
                var19 += py.c(var0.t);
                var14 += py.c(var0.u);
                cw var22 = new cw(var12, var19, var14);
                if (!var10 || var0.d(var22)) {
                    float var16 = var0.a(var22);
                    if (var16 > var9) {
                        var9 = var16;
                        var6 = var12;
                        var7 = var19;
                        var8 = var14;
                        var5 = true;
                    }
                }
            }
        }

        return var5 ? new bbg(var6, var7, var8) : null;
    }
}

