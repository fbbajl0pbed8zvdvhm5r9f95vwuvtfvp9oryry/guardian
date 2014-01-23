public class aaw extends abk {
    private zh a;
    private int b;

    public aaw(zh var1, qq var2, int var3, int var4, int var5) {
        super(var2, var3, var4, var5);
        this.a = var1;
    }

    @Override
    public boolean a(ado var1) {
        return false;
    }

    @Override
    public ado a(int var1) {
        if (this.e()) {
            this.b = this.b + Math.min(var1, this.d().b);
        }

        return super.a(var1);
    }

    @Override
    public void a(zh var1, ado var2) {
        this.b(var2);
        super.a(var1, var2);
    }

    @Override
    protected void a(ado var1, int var2) {
        this.b += var2;
        this.b(var1);
    }

    @Override
    protected void b(ado var1) {
        var1.a(this.a.o, this.a, this.b);
        if (!this.a.o.C) {
            int var2 = this.b;
            float var3 = afk.a().b(var1);
            if (var3 == 0.0F) {
                var2 = 0;
            } else if (var3 < 1.0F) {
                int var4 = py.d(var2 * var3);
                if (var4 < py.f(var2 * var3) && Math.random() < var2 * var3 - var4) {
                    var4++;
                }

                var2 = var4;
            }

            while (var2 > 0) {
                int var5 = sm.a(var2);
                var2 -= var5;
                this.a.o.d(new sm(this.a.o, this.a.s, this.a.t + 0.5, this.a.u + 0.5, var5));
            }
        }

        this.b = 0;
        if (var1.b() == adp.j) {
            this.a.a(ot.k, 1);
        }

        if (var1.b() == adp.aQ) {
            this.a.a(ot.p, 1);
        }
    }
}

