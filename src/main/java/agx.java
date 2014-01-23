import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class agx {
    private ado a;
    private ado b;
    private ado c;
    private int d;
    private int e;

    public agx(ea var1) {
        this.a(var1);
    }

    public agx(ado var1, ado var2, ado var3) {
        this(var1, var2, var3, 0, 7);
    }

    public agx(ado var1, ado var2, ado var3, int var4, int var5) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
        this.e = var5;
    }

    public agx(ado var1, ado var2) {
        this(var1, null, var2);
    }

    public agx(ado var1, adm var2) {
        this(var1, new ado(var2));
    }

    public ado a() {
        return this.a;
    }

    public ado b() {
        return this.b;
    }

    public boolean c() {
        return this.b != null;
    }

    public ado d() {
        return this.c;
    }

    public int e() {
        return this.d;
    }

    public int f() {
        return this.e;
    }

    public void g() {
        this.d++;
    }

    public void a(int var1) {
        this.e += var1;
    }

    public boolean h() {
        return this.d >= this.e;
    }

    @Environment(EnvType.CLIENT)
    public void i() {
        this.d = this.e;
    }

    public void a(ea var1) {
        ea var2 = var1.m("buy");
        this.a = ado.a(var2);
        ea var3 = var1.m("sell");
        this.c = ado.a(var3);
        if (var1.b("buyB", 10)) {
            this.b = ado.a(var1.m("buyB"));
        }

        if (var1.b("uses", 99)) {
            this.d = var1.f("uses");
        }

        if (var1.b("maxUses", 99)) {
            this.e = var1.f("maxUses");
        } else {
            this.e = 7;
        }
    }

    public ea j() {
        ea var1 = new ea();
        var1.a("buy", this.a.b(new ea()));
        var1.a("sell", this.c.b(new ea()));
        if (this.b != null) {
            var1.a("buyB", this.b.b(new ea()));
        }

        var1.a("uses", this.d);
        var1.a("maxUses", this.e);
        return var1;
    }
}

