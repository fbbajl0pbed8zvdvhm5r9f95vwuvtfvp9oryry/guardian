import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class sc {
    private static final Logger b = LogManager.getLogger();
    private static Map c = Maps.newHashMap();
    private static Map d = Maps.newHashMap();
    private static Map e = Maps.newHashMap();
    private static Map f = Maps.newHashMap();
    private static Map g = Maps.newHashMap();
    public static Map a = Maps.newLinkedHashMap();

    private static void a(Class var0, String var1, int var2) {
        if (c.containsKey(var1)) {
            throw new IllegalArgumentException("ID is already registered: " + var1);
        }

        if (e.containsKey(var2)) {
            throw new IllegalArgumentException("ID is already registered: " + var2);
        }

        c.put(var1, var0);
        d.put(var0, var1);
        e.put(var2, var0);
        f.put(var0, var2);
        g.put(var1, var2);
    }

    private static void a(Class var0, String var1, int var2, int var3, int var4) {
        a(var0, var1, var2);
        a.put(var2, new sd(var2, var3, var4));
    }

    public static ru a(String var0, ahn var1) {
        ru var2 = null;

        try {
            Class var3 = (Class)c.get(var0);
            if (var3 != null) {
                var2 = (ru)var3.getConstructor(ahn.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        return var2;
    }

    public static ru a(ea var0, ahn var1) {
        ru var2 = null;
        if ("Minecart".equals(var0.j("id"))) {
            var0.a("id", xm.a(var0.f("Type")).b());
            var0.o("Type");
        }

        try {
            Class var3 = (Class)c.get(var0.j("id"));
            if (var3 != null) {
                var2 = (ru)var3.getConstructor(ahn.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        if (var2 != null) {
            var2.f(var0);
        } else {
            b.warn("Skipping Entity with id " + var0.j("id"));
        }

        return var2;
    }

    public static ru a(int var0, ahn var1) {
        ru var2 = null;

        try {
            Class var3 = a(var0);
            if (var3 != null) {
                var2 = (ru)var3.getConstructor(ahn.class).newInstance(var1);
            }
        } catch (Exception var4) {
            var4.printStackTrace();
        }

        if (var2 == null) {
            b.warn("Skipping Entity with id " + var0);
        }

        return var2;
    }

    public static int a(ru var0) {
        Class var1 = var0.getClass();
        return f.containsKey(var1) ? (Integer)f.get(var1) : 0;
    }

    public static Class a(int var0) {
        return (Class)e.get(var0);
    }

    public static String b(ru var0) {
        return (String)d.get(var0.getClass());
    }

    @Environment(EnvType.CLIENT)
    public static int a(String var0) {
        Integer var1 = (Integer)g.get(var0);
        return var1 == null ? 90 : var1;
    }

    public static String b(int var0) {
        Class var1 = a(var0);
        return var1 != null ? (String)d.get(var1) : null;
    }

    public static void a() {
    }

    public static Set b() {
        return Collections.unmodifiableSet(g.keySet());
    }

    static {
        a(xj.class, "Item", 1);
        a(sm.class, "XPOrb", 2);
        a(sq.class, "LeashKnot", 8);
        a(sx.class, "Painting", 9);
        a(zm.class, "Arrow", 10);
        a(zt.class, "Snowball", 11);
        a(zq.class, "Fireball", 12);
        a(zs.class, "SmallFireball", 13);
        a(zw.class, "ThrownEnderpearl", 14);
        a(zn.class, "EyeOfEnderSignal", 15);
        a(zy.class, "ThrownPotion", 16);
        a(zx.class, "ThrownExpBottle", 17);
        a(sp.class, "ItemFrame", 18);
        a(zz.class, "WitherSkull", 19);
        a(xx.class, "PrimedTnt", 20);
        a(xi.class, "FallingSand", 21);
        a(zp.class, "FireworksRocketEntity", 22);
        a(xh.class, "Boat", 41);
        a(xt.class, xm.a.b(), 42);
        a(xn.class, xm.b.b(), 43);
        a(xr.class, xm.c.b(), 44);
        a(xw.class, xm.d.b(), 45);
        a(xs.class, xm.f.b(), 46);
        a(xu.class, xm.e.b(), 47);
        a(xo.class, xm.g.b(), 40);
        a(ss.class, "Mob", 48);
        a(yh.class, "Monster", 49);
        a(ya.class, "Creeper", 50, 894731, 0);
        a(ym.class, "Skeleton", 51, 12698049, 4802889);
        a(yo.class, "Spider", 52, 3419431, 11013646);
        a(yf.class, "Giant", 53);
        a(yr.class, "Zombie", 54, 44975, 7969893);
        a(yn.class, "Slime", 55, 5349438, 8306542);
        a(ye.class, "Ghast", 56, 16382457, 12369084);
        a(yi.class, "PigZombie", 57, 15373203, 5009705);
        a(yb.class, "Enderman", 58, 1447446, 0);
        a(xz.class, "CaveSpider", 59, 803406, 11013646);
        a(yl.class, "Silverfish", 60, 7237230, 3158064);
        a(xy.class, "Blaze", 61, 16167425, 16775294);
        a(yg.class, "LavaSlime", 62, 3407872, 16579584);
        a(wz.class, "EnderDragon", 63);
        a(xb.class, "WitherBoss", 64);
        a(wd.class, "Bat", 65, 4996656, 986895);
        a(yq.class, "Witch", 66, 3407872, 5349438);
        a(wn.class, "Pig", 90, 15771042, 14377823);
        a(wo.class, "Sheep", 91, 15198183, 16758197);
        a(wg.class, "Cow", 92, 4470310, 10592673);
        a(wf.class, "Chicken", 93, 10592673, 16711680);
        a(wr.class, "Squid", 94, 2243405, 7375001);
        a(wu.class, "Wolf", 95, 14144467, 13545366);
        a(wl.class, "MushroomCow", 96, 10489616, 12040119);
        a(wq.class, "SnowMan", 97);
        a(wm.class, "Ozelot", 98, 15720061, 5653556);
        a(ws.class, "VillagerGolem", 99);
        a(wh.class, "EntityHorse", 100, 12623485, 15656192);
        a(yw.class, "Villager", 120, 5651507, 12422002);
        a(wy.class, "EnderCrystal", 200);
    }
}

