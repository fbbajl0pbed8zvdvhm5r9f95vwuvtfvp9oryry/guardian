public class abz extends adm {
    private aju a;

    public abz(aju var1) {
        this.h = 1;
        this.a = var1;
        this.a(ace.f);
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        boolean var4 = this.a == ajz.a;
        bbe var5 = this.a(var2, var3, var4);
        if (var5 == null) {
            return var1;
        }

        if (var5.a == bbf.b) {
            cw var6 = var5.a();
            if (!var2.a(var3, var6)) {
                return var1;
            }

            if (var4) {
                if (!var3.a(var6, var5.b, var1)) {
                    return var1;
                }

                ayc var7 = var2.c(var6).o();
                int var8 = var2.g(var6);
                if (var7 == ayc.h && var8 == 0) {
                    var2.h(var6);
                    return this.a(var1, var3, adp.as);
                }

                if (var7 == ayc.i && var8 == 0) {
                    var2.h(var6);
                    return this.a(var1, var3, adp.at);
                }
            } else {
                if (this.a == ajz.a) {
                    return new ado(adp.ar);
                }

                cw var9 = var6.a(var5.b);
                if (!var3.a(var9, var5.b, var1)) {
                    return var1;
                }

                if (this.a(var2, var9) && !var3.bE.d) {
                    return new ado(adp.ar);
                }
            }
        }

        return var1;
    }

    private ado a(ado var1, zh var2, adm var3) {
        if (var2.bE.d) {
            return var1;
        }

        if (--var1.b <= 0) {
            return new ado(var3);
        }

        if (!var2.bm.a(new ado(var3))) {
            var2.a(new ado(var3, 1, 0), false);
        }

        return var1;
    }

    public boolean a(ahn var1, cw var2) {
        if (this.a == ajz.a) {
            return false;
        }

        ayc var3 = var1.c(var2).o();
        boolean var4 = !var3.a();
        if (!var1.d(var2) && !var4) {
            return false;
        }

        if (var1.s.o() && this.a == ajz.i) {
            int var5 = var2.n();
            int var6 = var2.o();
            int var7 = var2.p();
            var1.a(var5 + 0.5F, var6 + 0.5F, var7 + 0.5F, "random.fizz", 0.5F, 2.6F + (var1.r.nextFloat() - var1.r.nextFloat()) * 0.8F);

            for (int var8 = 0; var8 < 8; var8++) {
                var1.a("largesmoke", var5 + Math.random(), var6 + Math.random(), var7 + Math.random(), 0.0, 0.0, 0.0);
            }
        } else {
            if (!var1.C && var4 && !var3.d()) {
                var1.a(var2, true);
            }

            var1.d(var2, this.a, 0, 3);
        }

        return true;
    }
}

