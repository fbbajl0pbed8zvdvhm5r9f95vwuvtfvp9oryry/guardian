import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

public class pg {
    protected static Map a = Maps.newHashMap();
    public static List b = Lists.newArrayList();
    public static List c = Lists.newArrayList();
    public static List d = Lists.newArrayList();
    public static List e = Lists.newArrayList();
    public static oy f = new ov("stat.leaveGame", new gd("stat.leaveGame")).i().h();
    public static oy g = new ov("stat.playOneMinute", new gd("stat.playOneMinute"), oy.h).i().h();
    public static oy h = new ov("stat.walkOneCm", new gd("stat.walkOneCm"), oy.i).i().h();
    public static oy i = new ov("stat.swimOneCm", new gd("stat.swimOneCm"), oy.i).i().h();
    public static oy j = new ov("stat.fallOneCm", new gd("stat.fallOneCm"), oy.i).i().h();
    public static oy k = new ov("stat.climbOneCm", new gd("stat.climbOneCm"), oy.i).i().h();
    public static oy l = new ov("stat.flyOneCm", new gd("stat.flyOneCm"), oy.i).i().h();
    public static oy m = new ov("stat.diveOneCm", new gd("stat.diveOneCm"), oy.i).i().h();
    public static oy n = new ov("stat.minecartOneCm", new gd("stat.minecartOneCm"), oy.i).i().h();
    public static oy o = new ov("stat.boatOneCm", new gd("stat.boatOneCm"), oy.i).i().h();
    public static oy p = new ov("stat.pigOneCm", new gd("stat.pigOneCm"), oy.i).i().h();
    public static oy q = new ov("stat.horseOneCm", new gd("stat.horseOneCm"), oy.i).i().h();
    public static oy r = new ov("stat.jump", new gd("stat.jump")).i().h();
    public static oy s = new ov("stat.drop", new gd("stat.drop")).i().h();
    public static oy t = new ov("stat.damageDealt", new gd("stat.damageDealt"), oy.j).h();
    public static oy u = new ov("stat.damageTaken", new gd("stat.damageTaken"), oy.j).h();
    public static oy v = new ov("stat.deaths", new gd("stat.deaths")).h();
    public static oy w = new ov("stat.mobKills", new gd("stat.mobKills")).h();
    public static oy x = new ov("stat.animalsBred", new gd("stat.animalsBred")).h();
    public static oy y = new ov("stat.playerKills", new gd("stat.playerKills")).h();
    public static oy z = new ov("stat.fishCaught", new gd("stat.fishCaught")).h();
    public static oy A = new ov("stat.junkFished", new gd("stat.junkFished")).h();
    public static oy B = new ov("stat.treasureFished", new gd("stat.treasureFished")).h();
    public static final oy[] C = new oy[4096];
    public static final oy[] D = new oy[32000];
    public static final oy[] E = new oy[32000];
    public static final oy[] F = new oy[32000];

    public static void a() {
        c();
        d();
        e();
        b();
        ot.a();
        sc.a();
    }

    private static void b() {
        HashSet var0 = Sets.newHashSet();

        for (afq var2 : afo.a().b()) {
            if (var2.b() != null) {
                var0.add(var2.b().b());
            }
        }

        for (ado var6 : afk.a().b().values()) {
            var0.add(var6.b());
        }

        for (adm var7 : var0) {
            if (var7 != null) {
                int var3 = adm.b(var7);
                D[var3] = new ow("stat.craftItem." + var3, new gd("stat.craftItem", new ado(var7).E()), var7).h();
            }
        }

        a(D);
    }

    private static void c() {
        for (aju var1 : aju.c) {
            if (adm.a(var1) != null) {
                int var2 = aju.b(var1);
                if (var1.G()) {
                    C[var2] = new ow("stat.mineBlock." + var2, new gd("stat.mineBlock", new ado(var1).E()), adm.a(var1)).h();
                    e.add((ow)C[var2]);
                }
            }
        }

        a(C);
    }

    private static void d() {
        for (adm var1 : adm.e) {
            if (var1 != null) {
                int var2 = adm.b(var1);
                E[var2] = new ow("stat.useItem." + var2, new gd("stat.useItem", new ado(var1).E()), var1).h();
                if (!(var1 instanceof abs)) {
                    d.add((ow)E[var2]);
                }
            }
        }

        a(E);
    }

    private static void e() {
        for (adm var1 : adm.e) {
            if (var1 != null) {
                int var2 = adm.b(var1);
                if (var1.p()) {
                    F[var2] = new ow("stat.breakItem." + var2, new gd("stat.breakItem", new ado(var1).E()), var1).h();
                }
            }
        }

        a(F);
    }

    private static void a(oy[] var0) {
        a(var0, ajz.j, ajz.i);
        a(var0, ajz.l, ajz.k);
        a(var0, ajz.aP, ajz.aK);
        a(var0, ajz.am, ajz.al);
        a(var0, ajz.ay, ajz.ax);
        a(var0, ajz.aS, ajz.aR);
        a(var0, ajz.bV, ajz.bU);
        a(var0, ajz.aA, ajz.az);
        a(var0, ajz.bv, ajz.bu);
        a(var0, ajz.Q, ajz.P);
        a(var0, ajz.T, ajz.U);
        a(var0, ajz.bw, ajz.bx);
        a(var0, ajz.c, ajz.d);
        a(var0, ajz.ak, ajz.d);
    }

    private static void a(oy[] var0, aju var1, aju var2) {
        int var3 = aju.b(var1);
        int var4 = aju.b(var2);
        if (var0[var3] != null && var0[var4] == null) {
            var0[var4] = var0[var3];
        } else {
            b.remove(var0[var3]);
            e.remove(var0[var3]);
            c.remove(var0[var3]);
            var0[var3] = var0[var4];
        }
    }

    public static oy a(sd var0) {
        String var1 = sc.b(var0.a);
        return var1 == null ? null : new oy("stat.killEntity." + var1, new gd("stat.entityKill", new gd("entity." + var1 + ".name"))).h();
    }

    public static oy b(sd var0) {
        String var1 = sc.b(var0.a);
        return var1 == null ? null : new oy("stat.entityKilledBy." + var1, new gd("stat.entityKilledBy", new gd("entity." + var1 + ".name"))).h();
    }

    public static oy a(String var0) {
        return (oy)a.get(var0);
    }
}

