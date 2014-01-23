import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public abstract class ace {
    public static final ace[] a = new ace[12];
    public static final ace b = new acf(0, "buildingBlocks");
    public static final ace c = new acj(1, "decorations");
    public static final ace d = new ack(2, "redstone");
    public static final ace e = new acl(3, "transportation");
    public static final ace f = new acm(4, "misc").a(age.a);
    public static final ace g = new acn(5, "search").a("item_search.png");
    public static final ace h = new aco(6, "food");
    public static final ace i = new acp(7, "tools").a(age.h, age.i, age.j);
    public static final ace j = new acq(8, "combat").a(age.b, age.c, age.f, age.d, age.e, age.k, age.g);
    public static final ace k = new acg(9, "brewing");
    public static final ace l = new ach(10, "materials");
    public static final ace m = new aci(11, "inventory").a("inventory.png").k().i();
    private final int n;
    private final String o;
    private String p = "items.png";
    private boolean q = true;
    private boolean r = true;
    private age[] s;
    @Environment(EnvType.CLIENT)
    private ado t;

    public ace(int var1, String var2) {
        this.n = var1;
        this.o = var2;
        a[var1] = this;
    }

    @Environment(EnvType.CLIENT)
    public int a() {
        return this.n;
    }

    @Environment(EnvType.CLIENT)
    public String b() {
        return this.o;
    }

    @Environment(EnvType.CLIENT)
    public String c() {
        return "itemGroup." + this.b();
    }

    @Environment(EnvType.CLIENT)
    public ado d() {
        if (this.t == null) {
            this.t = new ado(this.e(), 1, this.f());
        }

        return this.t;
    }

    @Environment(EnvType.CLIENT)
    public abstract adm e();

    @Environment(EnvType.CLIENT)
    public int f() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    public String g() {
        return this.p;
    }

    public ace a(String var1) {
        this.p = var1;
        return this;
    }

    public ace i() {
        this.r = false;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public boolean h() {
        return this.r;
    }

    @Environment(EnvType.CLIENT)
    public boolean j() {
        return this.q;
    }

    public ace k() {
        this.q = false;
        return this;
    }

    public ace a(age... var1) {
        this.s = var1;
        return this;
    }

    @Environment(EnvType.CLIENT)
    public int l() {
        return this.n % 6;
    }

    @Environment(EnvType.CLIENT)
    public boolean m() {
        return this.n < 6;
    }

    @Environment(EnvType.CLIENT)
    public age[] n() {
        return this.s;
    }

    @Environment(EnvType.CLIENT)
    public boolean a(age var1) {
        if (this.s == null) {
            return false;
        }

        for (age var5 : this.s) {
            if (var5 == var1) {
                return true;
            }
        }

        return false;
    }

    @Environment(EnvType.CLIENT)
    public void a(List var1) {
        for (adm var3 : adm.e) {
            if (var3 != null && var3.p_() == this) {
                var3.a(var3, this, var1);
            }
        }

        if (this.n() != null) {
            this.a(var1, this.n());
        }
    }

    @Environment(EnvType.CLIENT)
    public void a(List var1, age... var2) {
        for (agd var6 : agd.b) {
            if (var6 != null && var6.B != null) {
                boolean var7 = false;

                for (int var8 = 0; var8 < var2.length && !var7; var8++) {
                    if (var6.B == var2[var8]) {
                        var7 = true;
                    }
                }

                if (var7) {
                    var1.add(adp.bR.a(new agm(var6, var6.b())));
                }
            }
        }
    }
}

