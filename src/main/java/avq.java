import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;

public class avq {
    private static final avz[] b = new avz[]{
        new avz(awh.class, 40, 0),
        new avz(awb.class, 5, 5),
        new avz(avx.class, 20, 0),
        new avz(awc.class, 20, 0),
        new avz(awd.class, 10, 6),
        new avz(awi.class, 5, 5),
        new avz(awf.class, 5, 5),
        new avz(avw.class, 5, 4),
        new avz(avu.class, 5, 4),
        new avr(avy.class, 10, 2),
        new avs(awa.class, 20, 1)
    };
    private static List c;
    private static Class d;
    static int a;
    private static final awe e = new awe(null);

    public static void a() {
        awp.a(avu.class, "SHCC");
        awp.a(avv.class, "SHFC");
        awp.a(avw.class, "SH5C");
        awp.a(avx.class, "SHLT");
        awp.a(avy.class, "SHLi");
        awp.a(awa.class, "SHPR");
        awp.a(awb.class, "SHPH");
        awp.a(awc.class, "SHRT");
        awp.a(awd.class, "SHRC");
        awp.a(awf.class, "SHSD");
        awp.a(awg.class, "SHStart");
        awp.a(awh.class, "SHS");
        awp.a(awi.class, "SHSSD");
    }

    public static void b() {
        c = Lists.newArrayList();

        for (avz var3 : b) {
            var3.c = 0;
            c.add(var3);
        }

        d = null;
    }

    private static boolean d() {
        boolean var0 = false;
        a = 0;

        for (avz var2 : c) {
            if (var2.d > 0 && var2.c < var2.d) {
                var0 = true;
            }

            a = a + var2.b;
        }

        return var0;
    }

    private static awj a(Class var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        awj var8 = null;
        if (var0 == awh.class) {
            var8 = awh.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awb.class) {
            var8 = awb.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == avx.class) {
            var8 = avx.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awc.class) {
            var8 = awc.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awd.class) {
            var8 = awd.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awi.class) {
            var8 = awi.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awf.class) {
            var8 = awf.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == avw.class) {
            var8 = avw.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == avu.class) {
            var8 = avu.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == avy.class) {
            var8 = avy.a(var1, var2, var3, var4, var5, var6, var7);
        } else if (var0 == awa.class) {
            var8 = awa.a(var1, var2, var3, var4, var5, var6, var7);
        }

        return var8;
    }

    private static awj b(awg var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        if (!d()) {
            return null;
        }

        if (d != null) {
            awj var8 = a(d, var1, var2, var3, var4, var5, var6, var7);
            d = null;
            if (var8 != null) {
                return var8;
            }
        }

        int var13 = 0;

        while (var13 < 5) {
            var13++;
            int var9 = var2.nextInt(a);

            for (avz var11 : c) {
                var9 -= var11.b;
                if (var9 < 0) {
                    if (!var11.a(var7) || var11 == var0.a) {
                        break;
                    }

                    awj var12 = a(var11.a, var1, var2, var3, var4, var5, var6, var7);
                    if (var12 != null) {
                        var11.c++;
                        var0.a = var11;
                        if (!var11.a()) {
                            c.remove(var11);
                        }

                        return var12;
                    }
                }
            }
        }

        atz var14 = avv.a(var1, var2, var3, var4, var5, var6);
        return var14 != null && var14.b > 1 ? new avv(var7, var2, var14, var6) : null;
    }

    private static awr c(awg var0, List var1, Random var2, int var3, int var4, int var5, de var6, int var7) {
        if (var7 > 50) {
            return null;
        }

        if (Math.abs(var3 - var0.c().a) <= 112 && Math.abs(var5 - var0.c().c) <= 112) {
            awj var8 = b(var0, var1, var2, var3, var4, var5, var6, var7 + 1);
            if (var8 != null) {
                var1.add(var8);
                var0.c.add(var8);
            }

            return var8;
        } else {
            return null;
        }
    }
}

