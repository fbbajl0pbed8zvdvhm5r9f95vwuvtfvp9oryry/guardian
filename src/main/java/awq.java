public class awq extends azu {
    private ea a = new ea();

    public awq(String var1) {
        super(var1);
    }

    @Override
    public void a(ea var1) {
        this.a = var1.m("Features");
    }

    @Override
    public void b(ea var1) {
        var1.a("Features", this.a);
    }

    public void a(ea var1, int var2, int var3) {
        this.a.a(b(var2, var3), var1);
    }

    public static String b(int var0, int var1) {
        return "[" + var0 + "," + var1 + "]";
    }

    public ea a() {
        return this.a;
    }
}

