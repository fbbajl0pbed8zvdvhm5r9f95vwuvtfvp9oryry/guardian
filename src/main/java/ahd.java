public class ahd extends qn {
    private final ea c;
    private final String d;

    public ahd(ahc var1, ea var2) {
        this(var1, var2.m("Properties"), var2.j("Type"), var2.f("Weight"));
    }

    public ahd(ahc var1, ea var2, String var3) {
        this(var1, var2, var3, 1);
    }

    private ahd(ahc var1, ea var2, String var3, int var4) {
        super(var4);
        this.b = var1;
        if (var3.equals("Minecart")) {
            if (var2 != null) {
                var3 = xm.a(var2.f("Type")).b();
            } else {
                var3 = "MinecartRideable";
            }
        }

        this.c = var2;
        this.d = var3;
    }

    public ea a() {
        ea var1 = new ea();
        var1.a("Properties", this.c);
        var1.a("Type", this.d);
        var1.a("Weight", this.a);
        return var1;
    }
}

