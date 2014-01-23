public abstract class xq extends xk implements qz {
    private ado[] a = new ado[36];
    private boolean b = true;

    public xq(ahn var1) {
        super(var1);
    }

    public xq(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
    }

    @Override
    public void a(ri var1) {
        super.a(var1);

        for (int var2 = 0; var2 < this.k_(); var2++) {
            ado var3 = this.a(var2);
            if (var3 != null) {
                float var4 = this.Z.nextFloat() * 0.8F + 0.1F;
                float var5 = this.Z.nextFloat() * 0.8F + 0.1F;
                float var6 = this.Z.nextFloat() * 0.8F + 0.1F;

                while (var3.b > 0) {
                    int var7 = this.Z.nextInt(21) + 10;
                    if (var7 > var3.b) {
                        var7 = var3.b;
                    }

                    var3.b -= var7;
                    xj var8 = new xj(this.o, this.s + var4, this.t + var5, this.u + var6, new ado(var3.b(), var7, var3.k()));
                    float var9 = 0.05F;
                    var8.v = this.Z.nextGaussian() * var9;
                    var8.w = this.Z.nextGaussian() * var9 + 0.2F;
                    var8.x = this.Z.nextGaussian() * var9;
                    this.o.d(var8);
                }
            }
        }
    }

    @Override
    public ado a(int var1) {
        return this.a[var1];
    }

    @Override
    public ado a(int var1, int var2) {
        if (this.a[var1] != null) {
            if (this.a[var1].b <= var2) {
                ado var4 = this.a[var1];
                this.a[var1] = null;
                return var4;
            }

            ado var3 = this.a[var1].a(var2);
            if (this.a[var1].b == 0) {
                this.a[var1] = null;
            }

            return var3;
        } else {
            return null;
        }
    }

    @Override
    public ado b(int var1) {
        if (this.a[var1] != null) {
            ado var2 = this.a[var1];
            this.a[var1] = null;
            return var2;
        } else {
            return null;
        }
    }

    @Override
    public void a(int var1, ado var2) {
        this.a[var1] = var2;
        if (var2 != null && var2.b > this.e()) {
            var2.b = this.e();
        }
    }

    @Override
    public void f() {
    }

    @Override
    public boolean a(zh var1) {
        return this.K ? false : !(var1.f(this) > 64.0);
    }

    @Override
    public void g() {
    }

    @Override
    public void l_() {
    }

    @Override
    public boolean b(int var1, ado var2) {
        return true;
    }

    @Override
    public String b_() {
        return this.d() ? this.z() : "container.minecart";
    }

    @Override
    public int e() {
        return 64;
    }

    @Override
    public void c(int var1) {
        this.b = false;
        super.c(var1);
    }

    @Override
    public void E() {
        if (this.b) {
            for (int var1 = 0; var1 < this.k_(); var1++) {
                ado var2 = this.a(var1);
                if (var2 != null) {
                    float var3 = this.Z.nextFloat() * 0.8F + 0.1F;
                    float var4 = this.Z.nextFloat() * 0.8F + 0.1F;
                    float var5 = this.Z.nextFloat() * 0.8F + 0.1F;

                    while (var2.b > 0) {
                        int var6 = this.Z.nextInt(21) + 10;
                        if (var6 > var2.b) {
                            var6 = var2.b;
                        }

                        var2.b -= var6;
                        xj var7 = new xj(this.o, this.s + var3, this.t + var4, this.u + var5, new ado(var2.b(), var6, var2.k()));
                        if (var2.p()) {
                            var7.f().d((ea)var2.q().b());
                        }

                        float var8 = 0.05F;
                        var7.v = this.Z.nextGaussian() * var8;
                        var7.w = this.Z.nextGaussian() * var8 + 0.2F;
                        var7.x = this.Z.nextGaussian() * var8;
                        this.o.d(var7);
                    }
                }
            }
        }

        super.E();
    }

    @Override
    protected void b(ea var1) {
        super.b(var1);
        ei var2 = new ei();

        for (int var3 = 0; var3 < this.a.length; var3++) {
            if (this.a[var3] != null) {
                ea var4 = new ea();
                var4.a("Slot", (byte)var3);
                this.a[var3].b(var4);
                var2.a(var4);
            }
        }

        var1.a("Items", var2);
    }

    @Override
    protected void a(ea var1) {
        super.a(var1);
        ei var2 = var1.c("Items", 10);
        this.a = new ado[this.k_()];

        for (int var3 = 0; var3 < var2.c(); var3++) {
            ea var4 = var2.b(var3);
            int var5 = var4.d("Slot") & 255;
            if (var5 >= 0 && var5 < this.a.length) {
                this.a[var5] = ado.a(var4);
            }
        }
    }

    @Override
    public boolean c(zh var1) {
        if (!this.o.C) {
            var1.a(this);
        }

        return true;
    }

    @Override
    protected void n() {
        int var1 = 15 - aac.b(this);
        float var2 = 0.98F + var1 * 0.001F;
        this.v *= var2;
        this.w *= 0.0;
        this.x *= var2;
    }

    @Override
    public int a_(int var1) {
        return 0;
    }

    @Override
    public void b(int var1, int var2) {
    }

    @Override
    public int i() {
        return 0;
    }

    @Override
    public boolean j() {
        return false;
    }

    @Override
    public void a(qy var1) {
    }

    @Override
    public qy k() {
        return qy.a;
    }
}

