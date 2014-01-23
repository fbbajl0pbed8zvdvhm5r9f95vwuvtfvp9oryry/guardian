import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnd {
    public String a;
    public String b;
    public String c;
    public String d;
    public long e;
    public int f = 7;
    public String g = "14w04a";
    public boolean h;
    public String i;
    private boolean j = true;
    private boolean k;
    private boolean l;
    private String m;

    public bnd(String var1, String var2) {
        this.a = var1;
        this.b = var2;
    }

    public ea a() {
        ea var1 = new ea();
        var1.a("name", this.a);
        var1.a("ip", this.b);
        var1.a("hideAddress", this.l);
        if (this.m != null) {
            var1.a("icon", this.m);
        }

        if (!this.j) {
            var1.a("acceptTextures", this.k);
        }

        return var1;
    }

    public boolean b() {
        return this.k;
    }

    public boolean c() {
        return this.j;
    }

    public void a(boolean var1) {
        this.k = var1;
        this.j = false;
    }

    public boolean d() {
        return this.l;
    }

    public void b(boolean var1) {
        this.l = var1;
    }

    public static bnd a(ea var0) {
        bnd var1 = new bnd(var0.j("name"), var0.j("ip"));
        var1.l = var0.n("hideAddress");
        if (var0.b("icon", 8)) {
            var1.a(var0.j("icon"));
        }

        if (var0.b("acceptTextures", 99)) {
            var1.a(var0.n("acceptTextures"));
        }

        return var1;
    }

    public String e() {
        return this.m;
    }

    public void a(String var1) {
        this.m = var1;
    }
}

