import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class x implements z {
    private static final Logger a = LogManager.getLogger();
    private final Map b = Maps.newHashMap();
    private final Set c = Sets.newHashSet();

    @Override
    public int a(aa var1, String var2) {
        var2 = var2.trim();
        if (var2.startsWith("/")) {
            var2 = var2.substring(1);
        }

        String[] var3 = var2.split(" ");
        String var4 = var3[0];
        var3 = a(var3);
        y var5 = (y)this.b.get(var4);
        int var6 = this.a(var5, var3);
        int var7 = 0;

        try {
            if (var5 == null) {
                throw new ct();
            }

            if (var5.a(var1)) {
                if (var6 > -1) {
                    List var8 = ab.b(var1, var3[var6], ru.class);
                    String var24 = var3[var6];

                    for (ru var11 : var8) {
                        var3[var6] = var11.aB().toString();

                        try {
                            var5.b(var1, var3);
                            var7++;
                        } catch (co var15) {
                            gd var13 = new gd(var15.getMessage(), var15.a());
                            var13.b().a(a.m);
                            var1.a(var13);
                        }
                    }

                    var3[var6] = var24;
                } else {
                    try {
                        var5.b(var1, var3);
                        var7++;
                    } catch (co var14) {
                        gd var25 = new gd(var14.getMessage(), var14.a());
                        var25.b().a(a.m);
                        var1.a(var25);
                    }
                }
            } else {
                gd var21 = new gd("commands.generic.permission");
                var21.b().a(a.m);
                var1.a(var21);
            }
        } catch (cu var16) {
            gd var23 = new gd("commands.generic.usage", new gd(var16.getMessage(), var16.a()));
            var23.b().a(a.m);
            var1.a(var23);
        } catch (co var17) {
            gd var22 = new gd(var17.getMessage(), var17.a());
            var22.b().a(a.m);
            var1.a(var22);
        } catch (Throwable var18) {
            gd var9 = new gd("commands.generic.exception");
            var9.b().a(a.m);
            var1.a(var9);
            a.error("Couldn't process command", var18);
        }

        return var7;
    }

    public y a(y var1) {
        List var2 = var1.b();
        this.b.put(var1.c(), var1);
        this.c.add(var1);
        if (var2 != null) {
            for (String var4 : var2) {
                y var5 = (y)this.b.get(var4);
                if (var5 == null || !var5.c().equals(var4)) {
                    this.b.put(var4, var1);
                }
            }
        }

        return var1;
    }

    private static String[] a(String[] var0) {
        String[] var1 = new String[var0.length - 1];

        for (int var2 = 1; var2 < var0.length; var2++) {
            var1[var2 - 1] = var0[var2];
        }

        return var1;
    }

    @Override
    public List b(aa var1, String var2) {
        String[] var3 = var2.split(" ", -1);
        String var4 = var3[0];
        if (var3.length == 1) {
            ArrayList var8 = Lists.newArrayList();

            for (Entry var7 : this.b.entrySet()) {
                if (v.a(var4, (String)var7.getKey()) && ((y)var7.getValue()).a(var1)) {
                    var8.add(var7.getKey());
                }
            }

            return var8;
        } else {
            if (var3.length > 1) {
                y var5 = (y)this.b.get(var4);
                if (var5 != null && var5.a(var1)) {
                    return var5.a(var1, a(var3));
                }
            }

            return null;
        }
    }

    @Override
    public List a(aa var1) {
        ArrayList var2 = Lists.newArrayList();

        for (y var4 : this.c) {
            if (var4.a(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    @Override
    public Map a() {
        return this.b;
    }

    private int a(y var1, String[] var2) {
        if (var1 == null) {
            return -1;
        }

        for (int var3 = 0; var3 < var2.length; var3++) {
            if (var1.b(var2, var3) && ab.a(var2[var3])) {
                return var3;
            }
        }

        return -1;
    }
}

