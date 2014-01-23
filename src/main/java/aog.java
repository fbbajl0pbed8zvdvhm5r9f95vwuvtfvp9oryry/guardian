import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class aog extends ajo {
    protected aog() {
        super(ayc.q);
        this.a(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
    }

    @Override
    public int b() {
        return -1;
    }

    @Override
    public boolean c() {
        return false;
    }

    @Override
    public boolean d() {
        return false;
    }

    @Override
    public void a(ahw var1, cw var2) {
        int var3 = var1.g(var2) & 7;
        de var4 = de.a(var3);
        switch (var4) {
            case b:
            default:
                this.a(0.25F, 0.0F, 0.25F, 0.75F, 0.5F, 0.75F);
                break;
            case c:
                this.a(0.25F, 0.25F, 0.5F, 0.75F, 0.75F, 1.0F);
                break;
            case d:
                this.a(0.25F, 0.25F, 0.0F, 0.75F, 0.75F, 0.5F);
                break;
            case e:
                this.a(0.5F, 0.25F, 0.25F, 1.0F, 0.75F, 0.75F);
                break;
            case f:
                this.a(0.0F, 0.25F, 0.25F, 0.5F, 0.75F, 0.75F);
        }
    }

    @Override
    public bbd a(ahn var1, cw var2) {
        this.a((ahw)var1, var2);
        return super.a(var1, var2);
    }

    @Override
    public void a(ahn var1, cw var2, sr var3, ado var4) {
        int var5 = py.c(var3.y * 4.0F / 360.0F + 2.5) & 3;
        var1.a(var2, var5, 2);
    }

    @Override
    public app a(ahn var1, int var2) {
        return new aqn();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.bL;
    }

    @Override
    public int j(ahn var1, cw var2) {
        app var3 = var1.r(var2);
        return var3 != null && var3 instanceof aqn ? ((aqn)var3).a() : super.j(var1, var2);
    }

    @Override
    public int a(int var1) {
        return var1;
    }

    @Override
    public void a(ahn var1, cw var2, int var3, float var4, int var5) {
    }

    @Override
    public void a(ahn var1, cw var2, int var3, zh var4) {
        if (var4.bE.d) {
            var3 |= 8;
            var1.a(var2, var3, 4);
        }

        super.a(var1, var2, var3, var4);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        if (!var1.C) {
            if ((var4 & 8) == 0) {
                aqn var5 = (aqn)var1.r(var2);
                if (var5 != null) {
                    ado var6 = new ado(adp.bL, 1, this.j(var1, var2));
                    if (var5.a() == 3 && var5.c() != null && var5.c().length() > 0) {
                        var6.d(new ea());
                        var6.q().a("SkullOwner", var5.c());
                    }

                    this.a(var1, var2, var6);
                }
            }

            super.a(var1, var2, var3, var4);
        }
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.bL;
    }

    public boolean b(ahn var1, cw var2, ado var3) {
        if (var3.k() == 1 && var2.o() >= 2 && var1.aa() != qs.a && !var1.C) {
            for (dg var7 : dg.d()) {
                for (int var8 = -1; var8 < 2; var8++) {
                    cw var9 = var2.a(var7, var8);
                    cw var10 = var9.a(var7, 1);
                    cw var11 = var9.a(var7, -1);
                    cw var12 = var10.b();
                    cw var13 = var9.b();
                    cw var14 = var11.b();
                    cw var15 = var13.b();
                    if (var1.c(var12) == ajz.aM && var1.c(var13) == ajz.aM && var1.c(var15) == ajz.aM && var1.c(var14) == ajz.aM) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    public void a(ahn var1, cw var2, aqn var3) {
        if (var3.a() == 1 && var2.o() >= 2 && var1.aa() != qs.a && !var1.C) {
            for (dg var7 : dg.d()) {
                for (int var8 = -1; var8 < 2; var8++) {
                    cw var9 = var2.a(var7, var8);
                    cw var10 = var9.a(var7, 1);
                    cw var11 = var9.a(var7, -1);
                    cw var12 = var10.b();
                    cw var13 = var9.b();
                    cw var14 = var11.b();
                    cw var15 = var13.b();
                    if (var1.c(var12) == ajz.aM
                        && var1.c(var13) == ajz.aM
                        && var1.c(var15) == ajz.aM
                        && var1.c(var14) == ajz.aM
                        && this.a(var1, var10, 1)
                        && this.a(var1, var9, 1)
                        && this.a(var1, var11, 1)) {
                        var1.a(var10, 8, 2);
                        var1.a(var9, 8, 2);
                        var1.a(var11, 8, 2);
                        var1.d(var10, ajz.a, 0, 2);
                        var1.d(var9, ajz.a, 0, 2);
                        var1.d(var11, ajz.a, 0, 2);
                        var1.d(var12, ajz.a, 0, 2);
                        var1.d(var13, ajz.a, 0, 2);
                        var1.d(var14, ajz.a, 0, 2);
                        var1.d(var15, ajz.a, 0, 2);
                        xb var16 = new xb(var1);
                        var16.b(var9.n() + 0.5, var9.o() - 1.45, var9.p() + 0.5, var7 == dg.a ? 0.0F : 90.0F, 0.0F);
                        var16.aM = var7 == dg.a ? 0.0F : 90.0F;
                        var16.ca();

                        for (zh var18 : var1.a(zh.class, var16.C.b(50.0, 50.0, 50.0))) {
                            var18.a(ot.I);
                        }

                        var1.d(var16);

                        for (int var19 = 0; var19 < 120; var19++) {
                            var1.a(
                                "snowballpoof",
                                var9.n() + var1.r.nextDouble(),
                                var9.o() - 2 + var1.r.nextDouble() * 3.9,
                                var9.p() + var1.r.nextDouble(),
                                0.0,
                                0.0,
                                0.0
                            );
                        }

                        var1.c(var10, ajz.a);
                        var1.c(var9, ajz.a);
                        var1.c(var11, ajz.a);
                        var1.c(var12, ajz.a);
                        var1.c(var13, ajz.a);
                        var1.c(var14, ajz.a);
                        var1.c(var15, ajz.a);
                        return;
                    }
                }
            }
        }
    }

    private boolean a(ahn var1, cw var2, int var3) {
        if (var1.c(var2) != this) {
            return false;
        }

        app var4 = var1.r(var2);
        return var4 != null && var4 instanceof aqn ? ((aqn)var4).a() == var3 : false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(qv var1) {
    }

    @Environment(EnvType.CLIENT)
    @Override
    public qu a(de var1, int var2) {
        return ajz.aM.c(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String O() {
        return this.N() + "_" + aem.a[0];
    }
}

