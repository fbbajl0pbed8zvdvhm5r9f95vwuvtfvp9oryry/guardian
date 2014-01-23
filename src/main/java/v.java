import com.google.common.collect.Lists;
import com.google.common.primitives.Doubles;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;

public abstract class v implements y {
    private static u a;

    public int a() {
        return 4;
    }

    @Override
    public List b() {
        return null;
    }

    @Override
    public boolean a(aa var1) {
        return var1.a(this.a(), this.c());
    }

    @Override
    public List a(aa var1, String[] var2) {
        return null;
    }

    public static int a(String var0) {
        try {
            return Integer.parseInt(var0);
        } catch (NumberFormatException var2) {
            throw new cq("commands.generic.num.invalid", var0);
        }
    }

    public static int a(String var0, int var1) {
        return a(var0, var1, Integer.MAX_VALUE);
    }

    public static int a(String var0, int var1, int var2) {
        int var3 = a(var0);
        if (var3 < var1) {
            throw new cq("commands.generic.num.tooSmall", var3, var1);
        } else if (var3 > var2) {
            throw new cq("commands.generic.num.tooBig", var3, var2);
        } else {
            return var3;
        }
    }

    public static cw a(aa var0, String[] var1, int var2, boolean var3) {
        cw var4 = var0.e_();
        return new cw(
            b(var4.n(), var1[var2 + 0], -30000000, 30000000, var3),
            b(var4.o(), var1[var2 + 1], 0, 256, false),
            b(var4.p(), var1[var2 + 2], -30000000, 30000000, var3)
        );
    }

    public static double b(String var0) {
        try {
            double var1 = Double.parseDouble(var0);
            if (!Doubles.isFinite(var1)) {
                throw new cq("commands.generic.num.invalid", var0);
            } else {
                return var1;
            }
        } catch (NumberFormatException var3) {
            throw new cq("commands.generic.num.invalid", var0);
        }
    }

    public static double a(String var0, double var1) {
        return a(var0, var1, Double.MAX_VALUE);
    }

    public static double a(String var0, double var1, double var3) {
        double var5 = b(var0);
        if (var5 < var1) {
            throw new cq("commands.generic.double.tooSmall", var5, var1);
        } else if (var5 > var3) {
            throw new cq("commands.generic.double.tooBig", var5, var3);
        } else {
            return var5;
        }
    }

    public static boolean c(String var0) {
        if (var0.equals("true") || var0.equals("1")) {
            return true;
        } else if (!var0.equals("false") && !var0.equals("0")) {
            throw new co("commands.generic.boolean.invalid", var0);
        } else {
            return false;
        }
    }

    public static np b(aa var0) {
        if (var0 instanceof np) {
            return (np)var0;
        } else {
            throw new cs("You must specify which player you wish to perform this action on.");
        }
    }

    public static np a(aa var0, String var1) {
        np var2 = ab.a(var0, var1);
        if (var2 == null) {
            try {
                var2 = MinecraftServer.H().ag().a(UUID.fromString(var1));
            } catch (IllegalArgumentException var4) {
            }
        }

        if (var2 == null) {
            var2 = MinecraftServer.H().ag().e(var1);
        }

        if (var2 == null) {
            throw new cs();
        } else {
            return var2;
        }
    }

    public static ru b(aa var0, String var1) {
        return a(var0, var1, ru.class);
    }

    public static ru a(aa var0, String var1, Class var2) {
        ru var3 = ab.a(var0, var1, var2);
        if (var3 == null) {
            var3 = MinecraftServer.H().ag().e(var1);
        }

        if (var3 == null) {
            try {
                var3 = MinecraftServer.H().a(UUID.fromString(var1));
            } catch (IllegalArgumentException var5) {
                throw new cp("commands.generic.entity.invalidUuid");
            }
        }

        if (var3 != null && var2.isAssignableFrom(var3.getClass())) {
            return var3;
        } else {
            throw new cp();
        }
    }

    public static String c(aa var0, String var1) {
        try {
            return a(var0, var1).b_();
        } catch (cs var3) {
            if (ab.b(var1)) {
                throw var3;
            } else {
                return var1;
            }
        }
    }

    public static fv a(aa var0, String[] var1, int var2) {
        return b(var0, var1, var2, false);
    }

    public static fv b(aa var0, String[] var1, int var2, boolean var3) {
        gc var4 = new gc("");

        for (int var5 = var2; var5 < var1.length; var5++) {
            if (var5 > var2) {
                var4.a(" ");
            }

            fv var6 = new gc(var1[var5]);
            if (var3) {
                fv var7 = ab.c(var0, var1[var5]);
                if (var7 != null) {
                    var6 = var7;
                } else if (ab.b(var1[var5])) {
                    throw new cs();
                }
            }

            var4.a(var6);
        }

        return var4;
    }

    public static String a(String[] var0, int var1) {
        StringBuilder var2 = new StringBuilder();

        for (int var3 = var1; var3 < var0.length; var3++) {
            if (var3 > var1) {
                var2.append(" ");
            }

            String var4 = var0[var3];
            var2.append(var4);
        }

        return var2.toString();
    }

    public static w a(double var0, String var2, boolean var3) {
        return a(var0, var2, -30000000, 30000000, var3);
    }

    public static w a(double var0, String var2, int var3, int var4, boolean var5) {
        boolean var6 = var2.startsWith("~");
        if (var6 && Double.isNaN(var0)) {
            throw new cq("commands.generic.num.invalid", var0);
        }

        double var7 = 0.0;
        if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
                var2 = var2.substring(1);
            }

            var7 += b(var2);
            if (!var9 && !var6 && var5) {
                var7 += 0.5;
            }
        }

        if (var3 != 0 || var4 != 0) {
            if (var7 < var3) {
                throw new cq("commands.generic.double.tooSmall", var7, var3);
            }

            if (var7 > var4) {
                throw new cq("commands.generic.double.tooBig", var7, var4);
            }
        }

        return new w(var7 + (var6 ? var0 : 0.0), var7, var6);
    }

    public static double b(double var0, String var2, boolean var3) {
        return b(var0, var2, -30000000, 30000000, var3);
    }

    public static double b(double var0, String var2, int var3, int var4, boolean var5) {
        boolean var6 = var2.startsWith("~");
        if (var6 && Double.isNaN(var0)) {
            throw new cq("commands.generic.num.invalid", var0);
        }

        double var7 = var6 ? var0 : 0.0;
        if (!var6 || var2.length() > 1) {
            boolean var9 = var2.contains(".");
            if (var6) {
                var2 = var2.substring(1);
            }

            var7 += b(var2);
            if (!var9 && !var6 && var5) {
                var7 += 0.5;
            }
        }

        if (var3 != 0 || var4 != 0) {
            if (var7 < var3) {
                throw new cq("commands.generic.double.tooSmall", var7, var3);
            }

            if (var7 > var4) {
                throw new cq("commands.generic.double.tooBig", var7, var4);
            }
        }

        return var7;
    }

    public static adm d(aa var0, String var1) {
        adm var2 = (adm)adm.e.a(var1);
        if (var2 == null) {
            throw new cq("commands.give.notFound", var1);
        } else {
            return var2;
        }
    }

    public static aju e(aa var0, String var1) {
        if (!aju.c.b(var1)) {
            throw new cq("commands.give.notFound", var1);
        } else {
            aju var2 = (aju)aju.c.a(var1);
            if (var2 == null) {
                throw new cq("commands.give.notFound", var1);
            } else {
                return var2;
            }
        }
    }

    public static String a(Object[] var0) {
        StringBuilder var1 = new StringBuilder();

        for (int var2 = 0; var2 < var0.length; var2++) {
            String var3 = var0[var2].toString();
            if (var2 > 0) {
                if (var2 == var0.length - 1) {
                    var1.append(" and ");
                } else {
                    var1.append(", ");
                }
            }

            var1.append(var3);
        }

        return var1.toString();
    }

    public static fv a(List var0) {
        gc var1 = new gc("");

        for (int var2 = 0; var2 < var0.size(); var2++) {
            if (var2 > 0) {
                if (var2 == var0.size() - 1) {
                    var1.a(" and ");
                } else if (var2 > 0) {
                    var1.a(", ");
                }
            }

            var1.a((fv)var0.get(var2));
        }

        return var1;
    }

    public static String a(Collection var0) {
        return a(var0.toArray(new String[var0.size()]));
    }

    public static boolean a(String var0, String var1) {
        return var1.regionMatches(true, 0, var0, 0, var0.length());
    }

    public static List a(String[] var0, String... var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = Lists.newArrayList();

        for (String var7 : var1) {
            if (a(var2, var7)) {
                var3.add(var7);
            }
        }

        return var3;
    }

    public static List a(String[] var0, Iterable var1) {
        String var2 = var0[var0.length - 1];
        ArrayList var3 = Lists.newArrayList();

        for (String var5 : var1) {
            if (a(var2, var5)) {
                var3.add(var5);
            }
        }

        return var3;
    }

    @Override
    public boolean b(String[] var1, int var2) {
        return false;
    }

    public static void a(aa var0, String var1, Object... var2) {
        a(var0, 0, var1, var2);
    }

    public static void a(aa var0, int var1, String var2, Object... var3) {
        if (a != null) {
            a.a(var0, var1, var2, var3);
        }
    }

    public static void a(u var0) {
        a = var0;
    }

    public int a(y var1) {
        return this.c().compareTo(var1.c());
    }
}

