public class uh extends uq {
    private final yw c;
    private boolean d;
    private boolean e;
    private int f;

    public uh(yw var1, double var2) {
        super(var1, var2, 16);
        this.c = var1;
    }

    @Override
    public boolean a() {
        if (this.a <= 0) {
            if (!this.c.o.P().b("mobGriefing")) {
                return false;
            }

            this.f = -1;
            this.d = this.c.cj();
            this.e = this.c.ci();
        }

        return super.a();
    }

    @Override
    public boolean b() {
        return this.f >= 0 && super.b();
    }

    @Override
    public void c() {
        super.c();
    }

    @Override
    public void d() {
        super.d();
    }

    @Override
    public void e() {
        super.e();
        this.c.l().a(this.b.n() + 0.5, this.b.o() + 1, this.b.p() + 0.5, 10.0F, this.c.z());
        if (this.f()) {
            ahn var1 = this.c.o;
            cw var2 = this.b.a();
            aju var3 = var1.c(var2);
            int var4 = var1.g(var2);
            if (this.f == 0 && var3 instanceof akv && var4 == 7) {
                var1.a(var2, true);
            } else if (this.f == 1 && var3 == ajz.a) {
                rb var5 = this.c.cf();

                for (int var6 = 0; var6 < var5.k_(); var6++) {
                    ado var7 = var5.a(var6);
                    boolean var8 = false;
                    if (var7 != null) {
                        if (var7.b() == adp.N) {
                            var1.d(var2, ajz.aj, 0, 3);
                            var8 = true;
                        } else if (var7.b() == adp.bG) {
                            var1.d(var2, ajz.bN, 0, 3);
                            var8 = true;
                        } else if (var7.b() == adp.bF) {
                            var1.d(var2, ajz.bM, 0, 3);
                            var8 = true;
                        }
                    }

                    if (var8) {
                        var7.b--;
                        if (var7.b <= 0) {
                            var5.a(var6, null);
                        }
                        break;
                    }
                }
            }

            this.f = -1;
            this.a = 10;
        }
    }

    @Override
    protected boolean a(ahn var1, cw var2) {
        aju var3 = var1.c(var2);
        if (var3 == ajz.ak) {
            var2 = var2.a();
            var3 = var1.c(var2);
            int var4 = var1.g(var2);
            if (var3 instanceof akv && var4 == 7 && this.e && (this.f == 0 || this.f < 0)) {
                this.f = 0;
                return true;
            }

            if (var3 == ajz.a && this.d && (this.f == 1 || this.f < 0)) {
                this.f = 1;
                return true;
            }
        }

        return false;
    }
}

