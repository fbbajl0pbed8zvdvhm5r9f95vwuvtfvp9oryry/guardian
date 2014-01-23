public class tx extends ue {
    private final ss a;
    private final float b;
    private float c;
    private boolean d;
    private int e;
    private int f;

    public tx(ss var1, float var2) {
        this.a = var1;
        this.b = var2;
        this.a(7);
    }

    @Override
    public void c() {
        this.c = 0.0F;
    }

    @Override
    public void d() {
        this.d = false;
        this.c = 0.0F;
    }

    @Override
    public boolean a() {
        return this.a.aa() && this.a.l != null && this.a.l instanceof zh && (this.d || this.a.bF());
    }

    @Override
    public void e() {
        zh var1 = (zh)this.a.l;
        sz var2 = (sz)this.a;
        float var3 = py.g(var1.y - this.a.y) * 0.5F;
        if (var3 > 5.0F) {
            var3 = 5.0F;
        }

        if (var3 < -5.0F) {
            var3 = -5.0F;
        }

        this.a.y = py.g(this.a.y + var3);
        if (this.c < this.b) {
            this.c = this.c + (this.b - this.c) * 0.01F;
        }

        if (this.c > this.b) {
            this.c = this.b;
        }

        int var4 = py.c(this.a.s);
        int var5 = py.c(this.a.t);
        int var6 = py.c(this.a.u);
        float var7 = this.c;
        if (this.d) {
            if (this.e++ > this.f) {
                this.d = false;
            }

            var7 += var7 * 1.15F * py.a((float)this.e / this.f * (float) Math.PI);
        }

        float var8 = 0.91F;
        if (this.a.D) {
            var8 = this.a.o.c(new cw(py.d(var4), py.d(var5) - 1, py.d(var6))).K * 0.91F;
        }

        float var9 = 0.16277136F / (var8 * var8 * var8);
        float var10 = py.a(var2.y * (float) Math.PI / 180.0F);
        float var11 = py.b(var2.y * (float) Math.PI / 180.0F);
        float var12 = var2.bo() * var9;
        float var13 = Math.max(var7, 1.0F);
        var13 = var12 / var13;
        float var14 = var7 * var13;
        float var15 = -(var14 * var10);
        float var16 = var14 * var11;
        if (py.e(var15) > py.e(var16)) {
            if (var15 < 0.0F) {
                var15 -= this.a.M / 2.0F;
            }

            if (var15 > 0.0F) {
                var15 += this.a.M / 2.0F;
            }

            var16 = 0.0F;
        } else {
            var15 = 0.0F;
            if (var16 < 0.0F) {
                var16 -= this.a.M / 2.0F;
            }

            if (var16 > 0.0F) {
                var16 += this.a.M / 2.0F;
            }
        }

        int var17 = py.c(this.a.s + var15);
        int var18 = py.c(this.a.u + var16);
        azn var19 = new azn(py.d(this.a.M + 1.0F), py.d(this.a.N + var1.N + 1.0F), py.d(this.a.M + 1.0F));
        if (var4 != var17 || var6 != var18) {
            aju var20 = this.a.o.c(new cw(var4, var5, var6));
            boolean var21 = !this.a(var20) && (var20.o() != ayc.a || !this.a(this.a.o.c(new cw(var4, var5 - 1, var6))));
            if (var21
                && azp.a(this.a, var17, var5, var18, var19, false, false, true) == 0
                && azp.a(this.a, var4, var5 + 1, var6, var19, false, false, true) == 1
                && azp.a(this.a, var17, var5 + 1, var18, var19, false, false, true) == 1) {
                var2.n().a();
            }
        }

        if (!var1.bE.d && this.c >= this.b * 0.5F && this.a.aK().nextFloat() < 0.006F && !this.d) {
            ado var23 = var1.bh();
            if (var23 != null && var23.b() == adp.bM) {
                var23.a(1, var1);
                if (var23.b == 0) {
                    ado var24 = new ado(adp.aM);
                    var24.d(var23.d);
                    var1.bm.a[var1.bm.c] = var24;
                }
            }
        }

        this.a.f(0.0F, var7);
    }

    private boolean a(aju var1) {
        return var1.b() == 10 || var1 instanceof ama;
    }

    public boolean f() {
        return this.d;
    }

    public void g() {
        this.d = true;
        this.e = 0;
        this.f = this.a.aK().nextInt(841) + 140;
    }

    public boolean h() {
        return !this.f() && this.c > this.b * 0.3F;
    }
}

