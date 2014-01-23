public abstract class ty extends ue {
    protected ss a;
    protected cw b = cw.a;
    protected ale c;
    boolean d;
    float e;
    float f;

    public ty(ss var1) {
        this.a = var1;
    }

    @Override
    public boolean a() {
        if (!this.a.E) {
            return false;
        }

        vu var1 = this.a.o();
        azo var2 = var1.e();
        if (var2 != null && !var2.b() && var1.c()) {
            for (int var3 = 0; var3 < Math.min(var2.e() + 2, var2.d()); var3++) {
                azn var4 = var2.a(var3);
                this.b = new cw(var4.a, var4.b + 1, var4.c);
                if (!(this.a.e(this.b.n(), this.a.t, this.b.p()) > 2.25)) {
                    this.c = this.a(this.b);
                    if (this.c != null) {
                        return true;
                    }
                }
            }

            this.b = new cw(this.a).a();
            this.c = this.a(this.b);
            return this.c != null;
        } else {
            return false;
        }
    }

    @Override
    public boolean b() {
        return !this.d;
    }

    @Override
    public void c() {
        this.d = false;
        this.e = (float)(this.b.n() + 0.5F - this.a.s);
        this.f = (float)(this.b.p() + 0.5F - this.a.u);
    }

    @Override
    public void e() {
        float var1 = (float)(this.b.n() + 0.5F - this.a.s);
        float var2 = (float)(this.b.p() + 0.5F - this.a.u);
        float var3 = this.e * var1 + this.f * var2;
        if (var3 < 0.0F) {
            this.d = true;
        }
    }

    private ale a(cw var1) {
        aju var2 = this.a.o.c(var1);
        return var2 != ajz.ao ? null : (ale)var2;
    }
}

