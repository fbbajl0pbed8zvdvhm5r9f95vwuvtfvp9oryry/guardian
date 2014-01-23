public class aqe extends app {
    private adm a;
    private int f;

    public aqe() {
    }

    public aqe(adm var1, int var2) {
        this.a = var1;
        this.f = var2;
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        String var2 = adm.e.c(this.a);
        var1.a("Item", var2 == null ? "" : var2);
        var1.a("Data", this.f);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        if (var1.b("Item", 8)) {
            this.a = adm.d(var1.j("Item"));
        } else {
            this.a = adm.d(var1.f("Item"));
        }

        this.f = var1.f("Data");
    }

    @Override
    public gf s() {
        ea var1 = new ea();
        this.b(var1);
        var1.o("Item");
        var1.a("Item", adm.b(this.a));
        return new gs(this.c, 5, var1);
    }

    public void a(adm var1, int var2) {
        this.a = var1;
        this.f = var2;
    }

    public adm a() {
        return this.a;
    }

    public int b() {
        return this.f;
    }
}

