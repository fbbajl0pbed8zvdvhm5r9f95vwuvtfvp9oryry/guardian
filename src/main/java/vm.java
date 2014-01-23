public class vm extends vt {
    boolean a;
    private int b;

    public vm(sz var1, boolean var2) {
        super(var1, false);
        this.a = var2;
        this.a(1);
    }

    @Override
    public boolean a() {
        int var1 = this.c.aM();
        return var1 != this.b && this.a(this.c.aL(), false);
    }

    @Override
    public void c() {
        this.c.d(this.c.aL());
        this.b = this.c.aM();
        if (this.a) {
            double var1 = this.f();

            for (sz var5 : this.c
                .o
                .a(this.c.getClass(), new bbd(this.c.s, this.c.t, this.c.u, this.c.s + 1.0, this.c.t + 1.0, this.c.u + 1.0).b(var1, 10.0, var1))) {
                if (this.c != var5 && var5.q() == null && !var5.c(this.c.aL())) {
                    var5.d(this.c.aL());
                }
            }
        }

        super.c();
    }
}

