import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class agf {
    private static final Random a = new Random();
    private static final agl b = new agl(null);
    private static final agk c = new agk(null);
    private static final agi d = new agi(null);
    private static final agh e = new agh(null);

    public static int a(int var0, ado var1) {
        if (var1 == null) {
            return 0;
        }

        ei var2 = var1.r();
        if (var2 == null) {
            return 0;
        }

        for (int var3 = 0; var3 < var2.c(); var3++) {
            short var4 = var2.b(var3).e("id");
            short var5 = var2.b(var3).e("lvl");
            if (var4 == var0) {
                return var5;
            }
        }

        return 0;
    }

    public static Map a(ado var0) {
        LinkedHashMap var1 = Maps.newLinkedHashMap();
        ei var2 = var0.b() == adp.bR ? adp.bR.g(var0) : var0.r();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.c(); var3++) {
                short var4 = var2.b(var3).e("id");
                short var5 = var2.b(var3).e("lvl");
                var1.put(Integer.valueOf(var4), Integer.valueOf(var5));
            }
        }

        return var1;
    }

    public static void a(Map var0, ado var1) {
        ei var2 = new ei();

        for (int var4 : var0.keySet()) {
            agd var5 = agd.c(var4);
            if (var5 != null) {
                ea var6 = new ea();
                var6.a("id", (short)var4);
                var6.a("lvl", (short)((Integer)var0.get(var4)).intValue());
                var2.a(var6);
                if (var1.b() == adp.bR) {
                    adp.bR.a(var1, new agm(var5, (Integer)var0.get(var4)));
                }
            }
        }

        if (var2.c() > 0) {
            if (var1.b() != adp.bR) {
                var1.a("ench", var2);
            }
        } else if (var1.p()) {
            var1.q().o("ench");
        }
    }

    public static int a(int var0, ado[] var1) {
        if (var1 == null) {
            return 0;
        }

        int var2 = 0;

        for (ado var6 : var1) {
            int var7 = a(var0, var6);
            if (var7 > var2) {
                var2 = var7;
            }
        }

        return var2;
    }

    private static void a(agj var0, ado var1) {
        if (var1 != null) {
            ei var2 = var1.r();
            if (var2 != null) {
                for (int var3 = 0; var3 < var2.c(); var3++) {
                    short var4 = var2.b(var3).e("id");
                    short var5 = var2.b(var3).e("lvl");
                    if (agd.c(var4) != null) {
                        var0.a(agd.c(var4), var5);
                    }
                }
            }
        }
    }

    private static void a(agj var0, ado[] var1) {
        for (ado var5 : var1) {
            a(var0, var5);
        }
    }

    public static int a(ado[] var0, ri var1) {
        b.a = 0;
        b.b = var1;
        a(b, var0);
        if (b.a > 25) {
            b.a = 25;
        }

        return (b.a + 1 >> 1) + a.nextInt((b.a >> 1) + 1);
    }

    public static float a(sr var0, sr var1) {
        return a(var0.bh(), var1.bg());
    }

    public static float a(ado var0, sv var1) {
        c.a = 0.0F;
        c.b = var1;
        a(c, var0);
        return c.a;
    }

    public static void a(sr var0, ru var1) {
        d.b = var1;
        d.a = var0;
        a(d, var0.al());
        if (var1 instanceof zh) {
            a(d, var0.bh());
        }
    }

    public static void b(sr var0, ru var1) {
        e.a = var0;
        e.b = var1;
        a(e, var0.al());
        if (var0 instanceof zh) {
            a(e, var0.bh());
        }
    }

    public static int b(sr var0, sr var1) {
        return a(agd.n.A, var0.bh());
    }

    public static int a(sr var0) {
        return a(agd.o.A, var0.bh());
    }

    public static int b(sr var0) {
        return a(agd.h.A, var0.al());
    }

    public static int c(sr var0) {
        return a(agd.q.A, var0.bh());
    }

    public static boolean e(sr var0) {
        return a(agd.r.A, var0.bh()) > 0;
    }

    public static int f(sr var0) {
        return a(agd.t.A, var0.bh());
    }

    public static int g(sr var0) {
        return a(agd.y.A, var0.bh());
    }

    public static int h(sr var0) {
        return a(agd.z.A, var0.bh());
    }

    public static int i(sr var0) {
        return a(agd.p.A, var0.bh());
    }

    public static boolean j(sr var0) {
        return a(agd.i.A, var0.al()) > 0;
    }

    public static ado a(agd var0, sr var1) {
        for (ado var5 : var1.al()) {
            if (var5 != null && a(var0.A, var5) > 0) {
                return var5;
            }
        }

        return null;
    }

    public static int a(Random var0, int var1, int var2, ado var3) {
        adm var4 = var3.b();
        int var5 = var4.c();
        if (var5 <= 0) {
            return 0;
        }

        if (var2 > 15) {
            var2 = 15;
        }

        int var6 = var0.nextInt(8) + 1 + (var2 >> 1) + var0.nextInt(var2 + 1);
        if (var1 == 0) {
            return Math.max(var6 / 3, 1);
        } else {
            return var1 == 1 ? var6 * 2 / 3 + 1 : Math.max(var6, var2 * 2);
        }
    }

    public static ado a(Random var0, ado var1, int var2) {
        List var3 = b(var0, var1, var2);
        boolean var4 = var1.b() == adp.aG;
        if (var4) {
            var1.a(adp.bR);
        }

        if (var3 != null) {
            for (agm var6 : var3) {
                if (var4) {
                    adp.bR.a(var1, var6);
                } else {
                    var1.a(var6.b, var6.c);
                }
            }
        }

        return var1;
    }

    public static List b(Random var0, ado var1, int var2) {
        adm var3 = var1.b();
        int var4 = var3.c();
        if (var4 <= 0) {
            return null;
        }

        var4 /= 2;
        var4 = 1 + var0.nextInt((var4 >> 1) + 1) + var0.nextInt((var4 >> 1) + 1);
        int var5 = var4 + var2;
        float var6 = (var0.nextFloat() + var0.nextFloat() - 1.0F) * 0.15F;
        int var7 = (int)(var5 * (1.0F + var6) + 0.5F);
        if (var7 < 1) {
            var7 = 1;
        }

        ArrayList var8 = null;
        Map var9 = b(var7, var1);
        if (var9 != null && !var9.isEmpty()) {
            agm var10 = (agm)qm.a(var0, var9.values());
            if (var10 != null) {
                var8 = Lists.newArrayList();
                var8.add(var10);

                for (int var11 = var7; var0.nextInt(50) <= var11; var11 >>= 1) {
                    Iterator var12 = var9.keySet().iterator();

                    while (var12.hasNext()) {
                        Integer var13 = (Integer)var12.next();
                        boolean var14 = true;

                        for (agm var16 : var8) {
                            if (!var16.b.a(agd.c(var13))) {
                                var14 = false;
                                break;
                            }
                        }

                        if (!var14) {
                            var12.remove();
                        }
                    }

                    if (!var9.isEmpty()) {
                        agm var19 = (agm)qm.a(var0, var9.values());
                        var8.add(var19);
                    }
                }
            }
        }

        return var8;
    }

    public static Map b(int var0, ado var1) {
        adm var2 = var1.b();
        HashMap var3 = null;
        boolean var4 = var1.b() == adp.aG;

        for (agd var8 : agd.b) {
            if (var8 != null && (var8.B.a(var2) || var4)) {
                for (int var9 = var8.d(); var9 <= var8.b(); var9++) {
                    if (var0 >= var8.a(var9) && var0 <= var8.b(var9)) {
                        if (var3 == null) {
                            var3 = Maps.newHashMap();
                        }

                        var3.put(var8.A, new agm(var8, var9));
                    }
                }
            }
        }

        return var3;
    }
}

