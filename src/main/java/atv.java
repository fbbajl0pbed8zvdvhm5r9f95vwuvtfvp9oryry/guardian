import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class atv {
    private final List a = Lists.newArrayList();
    private final Map b = Maps.newHashMap();
    private int c;

    public int a() {
        return this.c;
    }

    public void a(int var1) {
        this.c = var1;
    }

    public Map b() {
        return this.b;
    }

    public List c() {
        return this.a;
    }

    public void d() {
        int var1 = 0;

        for (atw var3 : this.a) {
            var3.c(var1);
            var1 += var3.a();
        }
    }

    @Override
    public String toString() {
        StringBuilder var1 = new StringBuilder();
        var1.append(2);
        var1.append(";");

        for (int var2 = 0; var2 < this.a.size(); var2++) {
            if (var2 > 0) {
                var1.append(",");
            }

            var1.append(((atw)this.a.get(var2)).toString());
        }

        var1.append(";");
        var1.append(this.c);
        if (!this.b.isEmpty()) {
            var1.append(";");
            int var9 = 0;

            for (Entry var4 : this.b.entrySet()) {
                if (var9++ > 0) {
                    var1.append(",");
                }

                var1.append(((String)var4.getKey()).toLowerCase());
                Map var5 = (Map)var4.getValue();
                if (!var5.isEmpty()) {
                    var1.append("(");
                    int var6 = 0;

                    for (Entry var8 : var5.entrySet()) {
                        if (var6++ > 0) {
                            var1.append(" ");
                        }

                        var1.append((String)var8.getKey());
                        var1.append("=");
                        var1.append((String)var8.getValue());
                    }

                    var1.append(")");
                }
            }
        } else {
            var1.append(";");
        }

        return var1.toString();
    }

    private static atw a(String var0, int var1) {
        String[] var2 = var0.split("x", 2);
        int var3 = 1;
        int var5 = 0;
        if (var2.length == 2) {
            try {
                var3 = Integer.parseInt(var2[0]);
                if (var1 + var3 >= 256) {
                    var3 = 256 - var1;
                }

                if (var3 < 0) {
                    var3 = 0;
                }
            } catch (Throwable var7) {
                return null;
            }
        }

        int var4;
        try {
            String var6 = var2[var2.length - 1];
            var2 = var6.split(":", 2);
            var4 = Integer.parseInt(var2[0]);
            if (var2.length > 1) {
                var5 = Integer.parseInt(var2[1]);
            }

            if (aju.e(var4) == ajz.a) {
                var4 = 0;
                var5 = 0;
            }

            if (var5 < 0 || var5 > 15) {
                var5 = 0;
            }
        } catch (Throwable var8) {
            return null;
        }

        atw var10 = new atw(var3, aju.e(var4), var5);
        var10.c(var1);
        return var10;
    }

    private static List b(String var0) {
        if (var0 != null && var0.length() >= 1) {
            ArrayList var1 = Lists.newArrayList();
            String[] var2 = var0.split(",");
            int var3 = 0;

            for (String var7 : var2) {
                atw var8 = a(var7, var3);
                if (var8 == null) {
                    return null;
                }

                var1.add(var8);
                var3 += var8.a();
            }

            return var1;
        } else {
            return null;
        }
    }

    public static atv a(String var0) {
        if (var0 == null) {
            return e();
        }

        String[] var1 = var0.split(";", -1);
        int var2 = var1.length == 1 ? 0 : py.a(var1[0], 0);
        if (var2 >= 0 && var2 <= 2) {
            atv var3 = new atv();
            int var4 = var1.length == 1 ? 0 : 1;
            List var5 = b(var1[var4++]);
            if (var5 != null && !var5.isEmpty()) {
                var3.c().addAll(var5);
                var3.d();
                int var6 = aif.p.az;
                if (var2 > 0 && var1.length > var4) {
                    var6 = py.a(var1[var4++], var6);
                }

                var3.a(var6);
                if (var2 > 0 && var1.length > var4) {
                    String[] var7 = var1[var4++].toLowerCase().split(",");

                    for (String var11 : var7) {
                        String[] var12 = var11.split("\\(", 2);
                        HashMap var13 = Maps.newHashMap();
                        if (var12[0].length() > 0) {
                            var3.b().put(var12[0], var13);
                            if (var12.length > 1 && var12[1].endsWith(")") && var12[1].length() > 1) {
                                String[] var14 = var12[1].substring(0, var12[1].length() - 1).split(" ");

                                for (int var15 = 0; var15 < var14.length; var15++) {
                                    String[] var16 = var14[var15].split("=", 2);
                                    if (var16.length == 2) {
                                        var13.put(var16[0], var16[1]);
                                    }
                                }
                            }
                        }
                    }
                } else {
                    var3.b().put("village", Maps.newHashMap());
                }

                return var3;
            } else {
                return e();
            }
        } else {
            return e();
        }
    }

    public static atv e() {
        atv var0 = new atv();
        var0.a(aif.p.az);
        var0.c().add(new atw(1, ajz.h));
        var0.c().add(new atw(2, ajz.d));
        var0.c().add(new atw(1, ajz.c));
        var0.d();
        var0.b().put("village", Maps.newHashMap());
        return var0;
    }
}

