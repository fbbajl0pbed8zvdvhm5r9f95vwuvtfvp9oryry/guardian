import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class awx {
    public static void a() {
        awp.a(awz.class, "ViBH");
        awp.a(axa.class, "ViDF");
        awp.a(axb.class, "ViF");
        awp.a(axc.class, "ViL");
        awp.a(axe.class, "ViPH");
        awp.a(axf.class, "ViSH");
        awp.a(axg.class, "ViSmH");
        awp.a(axh.class, "ViST");
        awp.a(axi.class, "ViS");
        awp.a(axj.class, "ViStart");
        awp.a(axk.class, "ViSR");
        awp.a(axl.class, "ViTRH");
        awp.a(axo.class, "ViW");
    }

    public static List a(Random var0, int var1) {
        ArrayList var2 = Lists.newArrayList();
        var2.add(new axd(axf.class, 4, py.a(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new axd(axh.class, 20, py.a(var0, 0 + var1, 1 + var1)));
        var2.add(new axd(awz.class, 20, py.a(var0, 0 + var1, 2 + var1)));
        var2.add(new axd(axg.class, 3, py.a(var0, 2 + var1, 5 + var1 * 3)));
        var2.add(new axd(axe.class, 15, py.a(var0, 0 + var1, 2 + var1)));
        var2.add(new axd(axa.class, 3, py.a(var0, 1 + var1, 4 + var1)));
        var2.add(new axd(axb.class, 3, py.a(var0, 2 + var1, 4 + var1 * 2)));
        var2.add(new axd(axi.class, 15, py.a(var0, 0, 1 + var1)));
        var2.add(new axd(axl.class, 8, py.a(var0, 0 + var1, 3 + var1 * 2)));
        Iterator var3 = var2.iterator();

        while (var3.hasNext()) {
            if (((axd)var3.next()).d == 0) {
                var3.remove();
            }
        }

        return var2;
    }

    private static int a(List var0) {
        boolean var1 = false;
        int var2 = 0;

        for (axd var4 : var0) {
            if (var4.d > 0 && var4.c < var4.d) {
                var1 = true;
            }

            var2 += var4.b;
        }

        return var1 ? var2 : -1;
    }

    private static axm a(axj var0, axd var1, List var2, Random var3, int var4, int var5, int var6, de var7, int var8) {
        Class var9 = var1.a;
        axm var10 = null;
        if (var9 == axf.class) {
            var10 = axf.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axh.class) {
            var10 = axh.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == awz.class) {
            var10 = awz.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axg.class) {
            var10 = axg.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axe.class) {
            var10 = axe.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axa.class) {
            var10 = axa.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axb.class) {
            var10 = axb.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axi.class) {
            var10 = axi.a(var0, var2, var3, var4, var5, var6, var7, var8);
        } else if (var9 == axl.class) {
            var10 = axl.a(var0, var2, var3, var4, var5, var6, var7, var8);
        }

        return var10;
    }

    private static axm c(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        int var8 = a(var0.e);
        if (var8 <= 0) {
            return null;
        }

        int var9 = 0;

        while (var9 < 5) {
            var9++;
            int var10 = var2.nextInt(var8);

            for (axd var12 : var0.e) {
                var10 -= var12.b;
                if (var10 < 0) {
                    if (!var12.a(var7) || var12 == var0.d && var0.e.size() > 1) {
                        break;
                    }

                    axm var13 = a(var0, var12, var1, var2, var3, var4, var5, var6, var7);
                    if (var13 != null) {
                        var12.c++;
                        var0.d = var12;
                        if (!var12.a()) {
                            var0.e.remove(var12);
                        }

                        return var13;
                    }
                }
            }
        }

        atz var14 = axc.a(var0, var1, var2, var3, var4, var5, var6);
        return var14 != null ? new axc(var0, var7, var2, var14, var6) : null;
    }

    private static awr d(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.c().a) <= 112 && Math.abs(var5 - var0.c().c) <= 112) {
            axm var8 = c(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                int var9 = (var8.f.a + var8.f.d) / 2;
                int var10 = (var8.f.c + var8.f.f) / 2;
                int var11 = var8.f.d - var8.f.a;
                int var12 = var8.f.f - var8.f.c;
                int var13 = var11 > var12 ? var11 : var12;
                if (var0.e().a(var9, var10, var13 / 2 + 4, awv.e)) {
                    var1.add(var8);
                    var0.i.add(var8);
                    return var8;
                }
            }

            return null;
        } else {
            return null;
        }
    }

    private static awr e(axj var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        if (var7 > 3 + var0.c) {
            return null;
        }

        if (Math.abs(var3 - var0.c().a) <= 112 && Math.abs(var5 - var0.c().c) <= 112) {
            atz var8 = axk.a(var0, var1, var2, var3, var4, var5, var6);
            if (var8 != null && var8.b > 10) {
                axk var9 = new axk(var0, var7, var2, var8, var6);
                int var10 = (var9.f.a + var9.f.d) / 2;
                int var11 = (var9.f.c + var9.f.f) / 2;
                int var12 = var9.f.d - var9.f.a;
                int var13 = var9.f.f - var9.f.c;
                int var14 = var12 > var13 ? var12 : var13;
                if (var0.e().a(var10, var11, var14 / 2 + 4, awv.e)) {
                    var1.add(var9);
                    var0.j.add(var9);
                    return var9;
                }
            }

            return null;
        } else {
            return null;
        }
    }
}

