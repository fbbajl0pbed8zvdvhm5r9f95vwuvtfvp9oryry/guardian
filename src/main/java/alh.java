import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class alh extends ald {
    private final dc P = new cz();

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
        this.L = var1.a("furnace_side");
        this.M = var1.a("furnace_top");
        this.N = var1.a(this.N() + "_front_horizontal");
        this.O = var1.a(this.N() + "_front_vertical");
    }

    @Override
    protected dc a(ado var1) {
        return this.P;
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqb();
    }

    @Override
    protected void l(ahn var1, cw var2) {
        cy var3 = new cy(var1, var2);
        aqa var4 = (aqa)var3.h();
        if (var4 != null) {
            int var5 = var4.o();
            if (var5 < 0) {
                var1.b(1001, var2, 0);
            } else {
                ado var6 = var4.a(var5);
                de var7 = de.a(var1.g(var2) & 7);
                cw var8 = var2.a(var7);
                qq var9 = aqh.b(var1, var8.n(), var8.o(), var8.p());
                ado var11;
                if (var9 != null) {
                    var11 = aqh.a(var9, var6.m().a(1), var7.c());
                    if (var11 == null) {
                        var11 = var6.m();
                        if (--var11.b == 0) {
                            var11 = null;
                        }
                    } else {
                        var11 = var6.m();
                    }
                } else {
                    var11 = this.P.a(var3, var6);
                    if (var11 != null && var11.b == 0) {
                        var11 = null;
                    }
                }

                var4.a(var5, var11);
            }
        }
    }
}

