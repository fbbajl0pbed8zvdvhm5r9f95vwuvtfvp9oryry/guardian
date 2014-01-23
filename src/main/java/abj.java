public class abj extends abk {
    private final qq a;
    private zh b;
    private int c;

    public abj(zh var1, qq var2, qq var3, int var4, int var5, int var6) {
        super(var3, var4, var5, var6);
        this.b = var1;
        this.a = var2;
    }

    @Override
    public boolean a(ado var1) {
        return false;
    }

    @Override
    public ado a(int var1) {
        if (this.e()) {
            this.c = this.c + Math.min(var1, this.d().b);
        }

        return super.a(var1);
    }

    @Override
    protected void a(ado var1, int var2) {
        this.c += var2;
        this.b(var1);
    }

    @Override
    protected void b(ado var1) {
        var1.a(this.b.o, this.b, this.c);
        this.c = 0;
        if (var1.b() == adm.a(ajz.ai)) {
            this.b.a(ot.h, 1);
        }

        if (var1.b() instanceof ady) {
            this.b.a(ot.i, 1);
        }

        if (var1.b() == adm.a(ajz.al)) {
            this.b.a(ot.j, 1);
        }

        if (var1.b() instanceof adl) {
            this.b.a(ot.l, 1);
        }

        if (var1.b() == adp.P) {
            this.b.a(ot.m, 1);
        }

        if (var1.b() == adp.aU) {
            this.b.a(ot.n, 1);
        }

        if (var1.b() instanceof ady && ((ady)var1.b()).i() != adn.a) {
            this.b.a(ot.o, 1);
        }

        if (var1.b() instanceof aer) {
            this.b.a(ot.r, 1);
        }

        if (var1.b() == adm.a(ajz.bn)) {
            this.b.a(ot.E, 1);
        }

        if (var1.b() == adm.a(ajz.X)) {
            this.b.a(ot.G, 1);
        }
    }

    @Override
    public void a(zh var1, ado var2) {
        this.b(var2);

        for (int var3 = 0; var3 < this.a.k_(); var3++) {
            ado var4 = this.a.a(var3);
            if (var4 != null) {
                this.a.a(var3, 1);
                if (var4.b().u()) {
                    ado var5 = new ado(var4.b().t());
                    if (!var4.b().l(var4) || !this.b.bm.a(var5)) {
                        if (this.a.a(var3) == null) {
                            this.a.a(var3, var5);
                        } else {
                            this.b.a(var5, false);
                        }
                    }
                }
            }
        }
    }
}

