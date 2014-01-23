public class qy {
    public static final qy a = new qy("");
    private final String b;

    public qy(String var1) {
        this.b = var1;
    }

    public boolean a() {
        return this.b == null || this.b.isEmpty();
    }

    public String b() {
        return this.b;
    }

    public void a(ea var1) {
        var1.a("Lock", this.b);
    }

    public static qy b(ea var0) {
        if (var0.b("Lock", 8)) {
            String var1 = var0.j("Lock");
            return new qy(var1);
        } else {
            return a;
        }
    }
}

