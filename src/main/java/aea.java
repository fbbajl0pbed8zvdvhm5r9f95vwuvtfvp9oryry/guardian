import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aea extends adm {
    private Map a = Maps.newHashMap();
    private static final Map b = Maps.newLinkedHashMap();
    @Environment(EnvType.CLIENT)
    private qu c;
    @Environment(EnvType.CLIENT)
    private qu d;
    @Environment(EnvType.CLIENT)
    private qu m;

    public aea() {
        this.e(1);
        this.a(true);
        this.f(0);
        this.a(ace.k);
    }

    public List g(ado var1) {
        if (var1.p() && var1.q().b("CustomPotionEffects", 9)) {
            ArrayList var7 = Lists.newArrayList();
            ei var3 = var1.q().c("CustomPotionEffects", 10);

            for (int var4 = 0; var4 < var3.c(); var4++) {
                ea var5 = var3.b(var4);
                rq var6 = rq.b(var5);
                if (var6 != null) {
                    var7.add(var6);
                }
            }

            return var7;
        } else {
            List var2 = (List)this.a.get(var1.k());
            if (var2 == null) {
                var2 = aex.b(var1.k(), false);
                this.a.put(var1.k(), var2);
            }

            return var2;
        }
    }

    public List c(int var1) {
        List var2 = (List)this.a.get(var1);
        if (var2 == null) {
            var2 = aex.b(var1, false);
            this.a.put(var1, var2);
        }

        return var2;
    }

    @Override
    public ado b(ado var1, ahn var2, zh var3) {
        if (!var3.bE.d) {
            var1.b--;
        }

        if (!var2.C) {
            List var4 = this.g(var1);
            if (var4 != null) {
                for (rq var6 : var4) {
                    var3.c(new rq(var6));
                }
            }
        }

        if (!var3.bE.d) {
            if (var1.b <= 0) {
                return new ado(adp.bo);
            }

            var3.bm.a(new ado(adp.bo));
        }

        return var1;
    }

    @Override
    public int d_(ado var1) {
        return 32;
    }

    @Override
    public aes d(ado var1) {
        return aes.c;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        if (g(var1.k())) {
            if (!var3.bE.d) {
                var1.b--;
            }

            var2.a((ru)var3, "random.bow", 0.5F, 0.4F / (g.nextFloat() * 0.4F + 0.8F));
            if (!var2.C) {
                var2.d(new zy(var2, var3, var1));
            }

            return var1;
        } else {
            var3.a(var1, this.d_(var1));
            return var1;
        }
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu b_(int var1) {
        return g(var1) ? this.c : this.d;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(int var1, int var2) {
        return var2 == 0 ? this.m : super.a(var1, var2);
    }

    public static boolean g(int var0) {
        return (var0 & 16384) != 0;
    }

    @Override
    public String n(ado var1) {
        if (var1.k() == 0) {
            return dw.a("item.emptyPotion.name").trim();
        }

        String var2 = "";
        if (g(var1.k())) {
            var2 = dw.a("potion.prefix.grenade").trim() + " ";
        }

        List var3 = adp.bn.g(var1);
        if (var3 != null && !var3.isEmpty()) {
            String var5 = ((rq)var3.get(0)).f();
            var5 = var5 + ".postfix";
            return var2 + dw.a(var5).trim();
        } else {
            String var4 = aex.c(var1.k());
            return dw.a(var4).trim() + " " + super.n(var1);
        }
    }

    @Environment(EnvType.CLIENT)
    public int h(int var1) {
        return aex.a(var1, false);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int a(ado var1, int var2) {
        return var2 > 0 ? 16777215 : this.h(var1.k());
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean b() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    public boolean i(int var1) {
        List var2 = this.c(var1);
        if (var2 != null && !var2.isEmpty()) {
            for (rq var4 : var2) {
                if (rp.a[var4.a()].b()) {
                    return true;
                }
            }

            return false;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ado var1, zh var2, List var3, boolean var4) {
        if (var1.k() != 0) {
            List var5 = adp.bn.g(var1);
            HashMultimap var6 = HashMultimap.create();
            if (var5 != null && !var5.isEmpty()) {
                for (rq var8 : var5) {
                    Serializable var9 = dw.a(var8.f()).trim();
                    rp var10 = rp.a[var8.a()];
                    Map var11 = var10.k();
                    if (var11 != null && var11.size() > 0) {
                        for (Entry var13 : var11.entrySet()) {
                            tf var14 = (tf)var13.getValue();
                            tf var15 = new tf(var14.b(), var10.a(var8.c(), var14), var14.c());
                            var6.put(((td)var13.getKey()).a(), var15);
                        }
                    }

                    if (var8.c() > 0) {
                        var9 = var9 + " " + dw.a("potion.potency." + var8.c()).trim();
                    }

                    if (var8.b() > 20) {
                        var9 = var9 + " (" + rp.a(var8) + ")";
                    }

                    if (var10.f()) {
                        var3.add(a.m + var9);
                    } else {
                        var3.add(a.h + var9);
                    }
                }
            } else {
                Serializable var7 = dw.a("potion.empty").trim();
                var3.add(a.h + var7);
            }

            if (!var6.isEmpty()) {
                var3.add("");
                var3.add(a.f + dw.a("potion.effects.whenDrank"));

                for (Entry var18 : var6.entries()) {
                    tf var19 = (tf)var18.getValue();
                    double var20 = var19.d();
                    double var21;
                    if (var19.c() != 1 && var19.c() != 2) {
                        var21 = var19.d();
                    } else {
                        var21 = var19.d() * 100.0;
                    }

                    if (var20 > 0.0) {
                        var3.add(a.j + dw.a("attribute.modifier.plus." + var19.c(), ado.a.format(var21), dw.a("attribute.name." + (String)var18.getKey())));
                    } else if (var20 < 0.0) {
                        var21 *= -1.0;
                        var3.add(a.m + dw.a("attribute.modifier.take." + var19.c(), ado.a.format(var21), dw.a("attribute.name." + (String)var18.getKey())));
                    }
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean e(ado var1) {
        List var2 = this.g(var1);
        return var2 != null && !var2.isEmpty();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(adm var1, ace var2, List var3) {
        super.a(var1, var2, var3);
        if (b.isEmpty()) {
            for (int var4 = 0; var4 <= 15; var4++) {
                for (int var5 = 0; var5 <= 1; var5++) {
                    int var6 = var4;
                    if (var5 == 0) {
                        var6 |= 8192;
                    } else {
                        var6 |= 16384;
                    }

                    for (int var7 = 0; var7 <= 2; var7++) {
                        int var8 = var6;
                        if (var7 != 0) {
                            if (var7 == 1) {
                                var8 |= 32;
                            } else if (var7 == 2) {
                                var8 |= 64;
                            }
                        }

                        List var9 = aex.b(var8, false);
                        if (var9 != null && !var9.isEmpty()) {
                            b.put(var9, var8);
                        }
                    }
                }
            }
        }

        for (int var11 : b.values()) {
            var3.add(new ado(var1, 1, var11));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.d = var1.a(this.w() + "_" + "bottle_drinkable");
        this.c = var1.a(this.w() + "_" + "bottle_splash");
        this.m = var1.a(this.w() + "_" + "overlay");
    }

    @Environment(EnvType.CLIENT)
    public static qu b(String var0) {
        if (var0.equals("bottle_drinkable")) {
            return adp.bn.d;
        } else if (var0.equals("bottle_splash")) {
            return adp.bn.c;
        } else {
            return var0.equals("overlay") ? adp.bn.m : null;
        }
    }
}

