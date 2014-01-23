public abstract class rr extends sz {
    protected int a;
    protected int b;
    private float br = -1.0F;
    private float bs;

    public rr(ahn var1) {
        super(var1);
    }

    public abstract rr a(rr var1);

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.bx) {
            if (!this.o.C) {
                Class var3 = sc.a(var2.k());
                if (var3 != null && var3.isAssignableFrom(this.getClass())) {
                    rr var4 = this.a(this);
                    if (var4 != null) {
                        var4.b(-24000);
                        var4.b(this.s, this.t, this.u, 0.0F, 0.0F);
                        this.o.d(var4);
                        if (var2.u()) {
                            var4.a(var2.s());
                        }

                        if (!var1.bE.d) {
                            var2.b--;
                            if (var2.b <= 0) {
                                var1.bm.a(var1.bm.c, null);
                            }
                        }
                    }
                }
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    protected void c() {
        super.c();
        this.af.a(12, new Integer(0));
    }

    public int d() {
        return this.af.c(12);
    }

    public void a(int var1, boolean var2) {
        int var3 = this.d();
        int var4 = var3;
        var3 += var1 * 20;
        if (var3 > 0) {
            var3 = 0;
            if (var4 < 0) {
                this.f();
            }
        }

        int var5 = var3 - var4;
        this.b(var3);
        if (var2) {
            this.a += var5;
            if (this.b == 0) {
                this.b = 40;
            }
        }

        if (this.d() == 0) {
            this.b(this.a);
        }
    }

    public void a(int var1) {
        this.a(var1, false);
    }

    public void b(int var1) {
        this.af.b(12, var1);
        this.a(this.g());
    }

    @Override
    public void b(ea var1) {
        super.b(var1);
        var1.a("Age", this.d());
        var1.a("ForcedAge", this.a);
    }

    @Override
    public void a(ea var1) {
        super.a(var1);
        this.b(var1.f("Age"));
        this.a = var1.f("ForcedAge");
    }

    @Override
    public void e() {
        super.e();
        if (this.o.C) {
            if (this.b > 0) {
                if (this.b % 4 == 0) {
                    this.o
                        .a(
                            "happyVillager",
                            this.s + this.Z.nextFloat() * this.M * 2.0F - this.M,
                            this.t + 0.5 + this.Z.nextFloat() * this.N,
                            this.u + this.Z.nextFloat() * this.M * 2.0F - this.M,
                            0.0,
                            0.0,
                            0.0
                        );
                }

                this.b--;
            }

            this.a(this.g());
        } else {
            int var1 = this.d();
            if (var1 < 0) {
                this.b(++var1);
                if (var1 == 0) {
                    this.f();
                }
            } else if (var1 > 0) {
                this.b(--var1);
            }
        }
    }

    protected void f() {
    }

    @Override
    public boolean g() {
        return this.d() < 0;
    }

    public void a(boolean var1) {
        this.a(var1 ? 0.5F : 1.0F);
    }

    @Override
    protected final void a(float var1, float var2) {
        boolean var3 = this.br > 0.0F;
        this.br = var1;
        this.bs = var2;
        if (!var3) {
            this.a(1.0F);
        }
    }

    protected final void a(float var1) {
        super.a((float)(this.br * var1), this.bs * var1);
    }
}

