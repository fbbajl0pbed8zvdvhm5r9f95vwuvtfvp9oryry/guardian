import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class app {
    private static final Logger a = LogManager.getLogger();
    private static Map f = Maps.newHashMap();
    private static Map g = Maps.newHashMap();
    protected ahn b;
    protected cw c = cw.a;
    protected boolean d;
    private int h = -1;
    protected aju e;

    private static void a(Class var0, String var1) {
        if (f.containsKey(var1)) {
            throw new IllegalArgumentException("Duplicate id: " + var1);
        }

        f.put(var1, var0);
        g.put(var0, var1);
    }

    public ahn aG() {
        return this.b;
    }

    public void a(ahn var1) {
        this.b = var1;
    }

    public boolean u() {
        return this.b != null;
    }

    public void a(ea var1) {
        this.c = new cw(var1.f("x"), var1.f("y"), var1.f("z"));
        if (var1.b("data", 99)) {
            this.c(var1.f("data"), 3);
        }
    }

    public void b(ea var1) {
        String var2 = (String)g.get(this.getClass());
        if (var2 == null) {
            throw new RuntimeException(this.getClass() + " is missing a mapping! This is a bug!");
        }

        var1.a("id", var2);
        var1.a("x", this.c.n());
        var1.a("y", this.c.o());
        var1.a("z", this.c.p());
    }

    public void n() {
    }

    public static app c(ea var0) {
        app var1 = null;

        try {
            Class var2 = (Class)f.get(var0.j("id"));
            if (var2 != null) {
                var1 = (app)var2.newInstance();
            }
        } catch (Exception var3) {
            var3.printStackTrace();
        }

        if (var1 != null) {
            var1.a(var0);
        } else {
            a.warn("Skipping BlockEntity with id " + var0.j("id"));
        }

        return var1;
    }

    public int v() {
        if (this.h == -1) {
            this.h = this.b.g(this.c);
        }

        return this.h;
    }

    public void g(int var1) {
        this.h = var1;
    }

    public void c(int var1, int var2) {
        this.h = var1;
        this.b.a(this.c, var1, var2);
    }

    public void f() {
        if (this.b != null) {
            this.h = this.b.g(this.c);
            this.b.b(this.c, this);
            if (this.x() != ajz.a) {
                this.b.f(this.c, this.x());
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public double a(double var1, double var3, double var5) {
        double var7 = this.c.n() + 0.5 - var1;
        double var9 = this.c.o() + 0.5 - var3;
        double var11 = this.c.p() + 0.5 - var5;
        return var7 * var7 + var9 * var9 + var11 * var11;
    }

    @Environment(EnvType.CLIENT)
    public double t() {
        return 4096.0;
    }

    public cw w() {
        return this.c;
    }

    public aju x() {
        if (this.e == null) {
            this.e = this.b.c(this.c);
        }

        return this.e;
    }

    public gf s() {
        return null;
    }

    public boolean y() {
        return this.d;
    }

    public void z() {
        this.d = true;
    }

    public void A() {
        this.d = false;
    }

    public boolean d(int var1, int var2) {
        return false;
    }

    public void B() {
        this.e = null;
        this.h = -1;
    }

    public void a(j var1) {
        var1.a("Name", new apq(this));
        j.a(var1, this.c, this.x(), this.v());
        var1.a("Actual block type", new apr(this));
        var1.a("Actual block data value", new aps(this));
    }

    public void a(cw var1) {
        this.c = var1;
    }

    static {
        a(aqf.class, "Furnace");
        a(apu.class, "Chest");
        a(aqd.class, "EnderChest");
        a(ami.class, "RecordPlayer");
        a(aqa.class, "Trap");
        a(aqb.class, "Dropper");
        a(aqm.class, "Sign");
        a(aqj.class, "MobSpawner");
        a(aql.class, "Music");
        a(aqu.class, "Piston");
        a(apt.class, "Cauldron");
        a(aqc.class, "EnchantTable");
        a(aqo.class, "Airportal");
        a(apw.class, "Control");
        a(apo.class, "Beacon");
        a(aqn.class, "Skull");
        a(apz.class, "DLDetector");
        a(aqh.class, "Hopper");
        a(apy.class, "Comparator");
        a(aqe.class, "FlowerPot");
    }
}

