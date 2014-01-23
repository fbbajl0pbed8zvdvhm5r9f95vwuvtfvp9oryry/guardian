import java.util.List;
import java.util.Random;

public class auc {
    private static final qo[] a = new qo[]{
        new qo(adp.j, 0, 1, 5, 10),
        new qo(adp.k, 0, 1, 3, 5),
        new qo(adp.ax, 0, 4, 9, 5),
        new qo(adp.aR, 4, 4, 9, 5),
        new qo(adp.i, 0, 1, 2, 3),
        new qo(adp.h, 0, 3, 8, 10),
        new qo(adp.P, 0, 1, 3, 15),
        new qo(adp.b, 0, 1, 1, 1),
        new qo(adm.a(ajz.aq), 0, 4, 8, 1),
        new qo(adp.bc, 0, 2, 4, 10),
        new qo(adp.bb, 0, 2, 4, 10),
        new qo(adp.av, 0, 1, 1, 3),
        new qo(adp.bX, 0, 1, 1, 1)
    };

    public static void a() {
        awp.a(aue.class, "MSCorridor");
        awp.a(auf.class, "MSCrossing");
        awp.a(aug.class, "MSRoom");
        awp.a(auh.class, "MSStairs");
    }

    private static awr a(List var0, Random var1, int var2, int var3, int var4, de var5, int var6) {
        int var7 = var1.nextInt(100);
        if (var7 >= 80) {
            atz var8 = auf.a(var0, var1, var2, var3, var4, var5);
            if (var8 != null) {
                return new auf(var6, var1, var8, var5);
            }
        } else if (var7 >= 70) {
            atz var9 = auh.a(var0, var1, var2, var3, var4, var5);
            if (var9 != null) {
                return new auh(var6, var1, var9, var5);
            }
        } else {
            atz var10 = aue.a(var0, var1, var2, var3, var4, var5);
            if (var10 != null) {
                return new aue(var6, var1, var10, var5);
            }
        }

        return null;
    }

    private static awr b(awr var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        if (var7 > 8) {
            return null;
        }

        if (Math.abs(var3 - var0.c().a) <= 80 && Math.abs(var5 - var0.c().c) <= 80) {
            awr var8 = a(var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var8.a(var0, var1, var2);
            }

            return var8;
        } else {
            return null;
        }
    }
}

