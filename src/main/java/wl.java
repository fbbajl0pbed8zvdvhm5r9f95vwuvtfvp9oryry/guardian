public class wl extends wg {
    public wl(ahn var1) {
        super(var1);
        this.a((float)0.9F, 1.3F);
    }

    @Override
    public boolean a(zh var1) {
        ado var2 = var1.bm.j();
        if (var2 != null && var2.b() == adp.z && this.d() >= 0) {
            if (var2.b == 1) {
                var1.bm.a(var1.bm.c, new ado(adp.A));
                return true;
            }

            if (var1.bm.a(new ado(adp.A)) && !var1.bE.d) {
                var1.bm.a(var1.bm.c, 1);
                return true;
            }
        }

        if (var2 != null && var2.b() == adp.aZ && this.d() >= 0) {
            this.E();
            this.o.a("largeexplode", this.s, this.t + this.N / 2.0F, this.u, 0.0, 0.0, 0.0);
            if (!this.o.C) {
                wg var3 = new wg(this.o);
                var3.b(this.s, this.t, this.u, this.y, this.z);
                var3.f(this.aU());
                var3.aM = this.aM;
                this.o.d(var3);

                for (int var4 = 0; var4 < 5; var4++) {
                    this.o.d(new xj(this.o, this.s, this.t + this.N, this.u, new ado(ajz.Q)));
                }

                var2.a(1, var1);
                this.a("mob.sheep.shear", (float)1.0F, 1.0F);
            }

            return true;
        } else {
            return super.a(var1);
        }
    }

    public wl c(rr var1) {
        return new wl(this.o);
    }
}

