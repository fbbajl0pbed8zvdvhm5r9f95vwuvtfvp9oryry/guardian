import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ano extends alb {
    private boolean a;
    @Environment(EnvType.CLIENT)
    private qu b;
    @Environment(EnvType.CLIENT)
    private qu M;

    protected ano(boolean var1) {
        super(ayc.C);
        this.a(true);
        this.a = var1;
        this.a(ace.b);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        if (var1 == de.b) {
            return this.b;
        } else if (var1 == de.a) {
            return this.b;
        } else if (var2 == 2 && var1 == de.c) {
            return this.M;
        } else if (var2 == 3 && var1 == de.f) {
            return this.M;
        } else if (var2 == 0 && var1 == de.d) {
            return this.M;
        } else {
            return var2 == 1 && var1 == de.e ? this.M : this.L;
        }
    }

    @Override
    public void b_(ahn var1, cw var2) {
        super.b_(var1, var2);
        this.m(var1, var2);
    }

    public boolean l(ahn var1, cw var2) {
        cw var3 = var2.b();
        cw var4 = var3.b();
        aju var5 = var1.c(var3);
        aju var6 = var1.c(var4);
        if (var5 == ajz.aE && var6 == ajz.aE) {
            return true;
        }

        if (var5 == ajz.S && var6 == ajz.S) {
            for (dg var10 : dg.d()) {
                cw var11 = var3.a(var10, -1);
                cw var12 = var3.a(var10, 1);
                if (var1.c(var11) == ajz.S && var1.c(var12) == ajz.S) {
                    return true;
                }
            }
        }

        return false;
    }

    private void m(ahn var1, cw var2) {
        cw var3 = var2.b();
        cw var4 = var3.b();
        aju var5 = var1.c(var3);
        aju var6 = var1.c(var4);
        if (var5 == ajz.aE && var6 == ajz.aE) {
            var1.d(var2, ajz.a, 0, 2);
            var1.d(var3, ajz.a, 0, 2);
            var1.d(var4, ajz.a, 0, 2);
            wq var15 = new wq(var1);
            var15.b(var2.n() + 0.5, var2.o() - 1.95, var2.p() + 0.5, 0.0F, 0.0F);
            var1.d(var15);

            for (int var16 = 0; var16 < 120; var16++) {
                var1.a("snowshovel", var2.n() + var1.r.nextDouble(), var2.o() - 2 + var1.r.nextDouble() * 2.5, var2.p() + var1.r.nextDouble(), 0.0, 0.0, 0.0);
            }

            var1.c(var2, ajz.a);
            var1.c(var3, ajz.a);
            var1.c(var4, ajz.a);
        } else if (var5 == ajz.S && var6 == ajz.S) {
            for (dg var10 : dg.d()) {
                cw var11 = var3.a(var10, -1);
                cw var12 = var3.a(var10, 1);
                if (var1.c(var11) == ajz.S && var1.c(var12) == ajz.S) {
                    var1.d(var2, ajz.a, 0, 2);
                    var1.d(var3, ajz.a, 0, 2);
                    var1.d(var4, ajz.a, 0, 2);
                    var1.d(var11, ajz.a, 0, 2);
                    var1.d(var12, ajz.a, 0, 2);
                    ws var13 = new ws(var1);
                    var13.i(true);
                    var13.b(var2.n() + 0.5, var2.o() - 1.95, var2.p() + 0.5, 0.0F, 0.0F);
                    var1.d(var13);

                    for (int var14 = 0; var14 < 120; var14++) {
                        var1.a(
                            "snowballpoof",
                            var2.n() + var1.r.nextDouble(),
                            var2.o() - 2 + var1.r.nextDouble() * 3.9,
                            var2.p() + var1.r.nextDouble(),
                            0.0,
                            0.0,
                            0.0
                        );
                    }

                    var1.c(var2, ajz.a);
                    var1.c(var3, ajz.a);
                    var1.c(var4, ajz.a);
                    var1.c(var11, ajz.a);
                    var1.c(var12, ajz.a);
                    return;
                }
            }
        }
    }

    @Override
    public boolean b(ahn var1, cw var2) {
        return var1.c(var2).J.j() && ahn.a(var1, var2.b());
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = py.c(var3.y * 4.0F / 360.0F + 2.5) & 3;
        var1.a(var2, var5, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.M = var1.a(this.N() + "_face_" + (this.a ? "on" : "off"));
        this.b = var1.a(this.N() + "_top");
        this.L = var1.a(this.N() + "_side");
    }
}

