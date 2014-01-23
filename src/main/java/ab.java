import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.server.MinecraftServer;

public class ab {
    private static final Pattern a = Pattern.compile("^@([pare])(?:\\[([\\w=,!-]*)\\])?$");
    private static final Pattern b = Pattern.compile("\\G([-!]?[\\w-]*)(?:$|,)");
    private static final Pattern c = Pattern.compile("\\G(\\w+)=([-!]?[\\w-]*)(?:$|,)");
    private static final Set d = Sets.newHashSet("x", "y", "z", "dx", "dy", "dz", "rm", "r");

    public static np a(aa var0, String var1) {
        return (np)a(var0, var1, np.class);
    }

    public static ru a(aa var0, String var1, Class var2) {
        List var3 = b(var0, var1, var2);
        return var3.size() == 1 ? (ru)var3.get(0) : null;
    }

    public static fv c(aa var0, String var1) {
        List var2 = b(var0, var1, ru.class);
        if (var2.isEmpty()) {
            return null;
        }

        ArrayList var3 = Lists.newArrayList();

        for (ru var5 : var2) {
            var3.add(var5.c_());
        }

        return v.a(var3);
    }

    public static List b(aa var0, String var1, Class var2) {
        Matcher var3 = a.matcher(var1);
        if (!var3.matches()) {
            return Collections.emptyList();
        }

        Map var4 = c(var3.group(2));
        String var5 = var3.group(1);
        cw var6 = a(var4, var0.e_());
        int var7 = a(var4, "rm", -1);
        int var8 = a(var4, "r", -1);
        int var9 = a(var4, "dx", -1);
        int var10 = a(var4, "dy", -1);
        int var11 = a(var4, "dz", -1);
        int var12 = a(var4, "c", !var5.equals("a") && !var5.equals("e") ? 1 : 0);
        int var13 = a(var4, "m", ahv.a.a());
        int var14 = a(var4, "lm", -1);
        int var15 = a(var4, "l", -1);
        Map var16 = a(var4);
        String var17 = a(var4, "type");
        String var18 = a(var4, "name");
        String var19 = a(var4, "team");
        boolean var20 = var18 != null && var18.startsWith("!");
        boolean var21 = var19 != null && var19.startsWith("!");
        boolean var22 = var17 != null && var17.startsWith("!");
        if (var20) {
            var18 = var18.substring(1);
        }

        if (var21) {
            var19 = var19.substring(1);
        }

        if (var22) {
            var17 = var17.substring(1);
        }

        String var23 = var18;
        String var24 = var19;
        String var25 = var17;
        ArrayList var26 = Lists.newArrayList();
        if (b(var4)) {
            var26.add(var0.d());
        } else {
            Collections.addAll(var26, MinecraftServer.H().b);
        }

        List var27 = Lists.newArrayList();

        for (ahn var29 : var26) {
            if (var29 != null) {
                sj var30 = new sj(sk.b, sf.f);
                if (var17 != null && var5.equals("e")) {
                    var30.a(new ac(var25, var22));
                } else if (!var5.equals("e")) {
                    var30.a(new ad());
                }

                if (var14 > -1 || var15 > -1) {
                    var30.a(new ae(var14, var15));
                }

                if (var13 != ahv.a.a()) {
                    var30.a(new af(var13));
                }

                if (var19 != null) {
                    var30.a(new ag(var24, var21));
                }

                if (var16 != null && var16.size() > 0) {
                    var30.a(new ah(var16));
                }

                if (var18 != null) {
                    var30.a(new ai(var23, var20));
                }

                if (var6 != null && (var7 >= 0 || var8 >= 0)) {
                    int var31 = var7 * var7;
                    int var32 = var8 * var8;
                    var30.a(new aj(var6, var7, var31, var8, var32));
                }

                if (var6 != null) {
                    if (var9 >= 0 || var10 >= 0 || var11 >= 0) {
                        bbd var34 = new bbd(var6.n(), var6.o(), var6.p(), var6.n() + var9 + 1, var6.o() + var10 + 1, var6.p() + var11 + 1);
                        var27.addAll(var29.a(var2, var34, var30));
                    } else if (var8 >= 0) {
                        bbd var33 = new bbd(var6.n() - var8, var6.o() - var8, var6.p() - var8, var6.n() + var8 + 1, var6.o() + var8 + 1, var6.p() + var8 + 1);
                        var27.addAll(var29.a(var2, var33, var30));
                    } else {
                        var27.addAll(var29.a(var2, var30));
                    }
                } else {
                    var27.addAll(var29.a(var2, var30));
                }
            }
        }

        if (!var5.equals("p") && !var5.equals("a")) {
            if (var5.equals("r")) {
                Collections.shuffle(var27);
            }
        } else if (var6 != null) {
            Collections.sort(var27, new ak(var6));
        }

        if (var12 != 0) {
            if (var12 < 0) {
                Collections.reverse(var27);
            }

            var27 = var27.subList(0, Math.min(Math.abs(var12), var27.size()));
        }

        return var27;
    }

    private static cw a(Map var0, cw var1) {
        return new cw(a(var0, "x", var1.n()), a(var0, "y", var1.o()), a(var0, "z", var1.p()));
    }

    private static boolean b(Map var0) {
        boolean var1 = false;

        for (String var3 : d) {
            if (var0.containsKey(var3)) {
                var1 = true;
            }
        }

        return var1;
    }

    private static int a(Map var0, String var1, int var2) {
        return var0.containsKey(var1) ? py.a((String)var0.get(var1), var2) : var2;
    }

    private static String a(Map var0, String var1) {
        return (String)var0.get(var1);
    }

    public static Map a(Map var0) {
        HashMap var1 = Maps.newHashMap();

        for (String var3 : var0.keySet()) {
            if (var3.startsWith("score_") && var3.length() > "score_".length()) {
                var1.put(var3.substring("score_".length()), py.a((String)var0.get(var3), 1));
            }
        }

        return var1;
    }

    public static boolean a(String var0) {
        Matcher var1 = a.matcher(var0);
        if (!var1.matches()) {
            return false;
        }

        Map var2 = c(var1.group(2));
        String var3 = var1.group(1);
        return a(var2, "c", !var3.equals("a") && !var3.equals("e") ? 1 : 0) != 1;
    }

    public static boolean a(String var0, String var1) {
        Matcher var2 = a.matcher(var0);
        return !var2.matches() ? false : var1 == null || var1.equals(var2.group(1));
    }

    public static boolean b(String var0) {
        return a(var0, null);
    }

    private static Map c(String var0) {
        HashMap var1 = Maps.newHashMap();
        if (var0 == null) {
            return var1;
        }

        int var2 = 0;
        int var3 = -1;

        for (Matcher var4 = b.matcher(var0); var4.find(); var3 = var4.end()) {
            String var5 = null;
            switch (var2++) {
                case 0:
                    var5 = "x";
                    break;
                case 1:
                    var5 = "y";
                    break;
                case 2:
                    var5 = "z";
                    break;
                case 3:
                    var5 = "r";
            }

            if (var5 != null && var4.group(1).length() > 0) {
                var1.put(var5, var4.group(1));
            }
        }

        if (var3 < var0.length()) {
            Matcher var6 = c.matcher(var3 == -1 ? var0 : var0.substring(var3));

            while (var6.find()) {
                var1.put(var6.group(1), var6.group(2));
            }
        }

        return var1;
    }
}

