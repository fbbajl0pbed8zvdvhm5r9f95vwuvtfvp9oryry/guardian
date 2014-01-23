public class wx extends ru {
    public final ww a;
    public final String b;

    public wx(ww var1, String var2, float var3, float var4) {
        super(var1.a());
        this.a(var3, var4);
        this.a = var1;
        this.b = var2;
    }

    @Override
    protected void c() {
    }

    @Override
    protected void a(ea var1) {
    }

    @Override
    protected void b(ea var1) {
    }

    @Override
    public boolean U() {
        return true;
    }

    @Override
    public boolean a(ri var1, float var2) {
        return this.b(var1) ? false : this.a.a(this, var1, var2);
    }

    @Override
    public boolean i(ru var1) {
        return this == var1 || this.a == var1;
    }
}

