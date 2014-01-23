public class acy extends adm {
    public acy() {
        this.a(ace.f);
    }

    @Override
    public boolean a(ado var1, zh var2, ahn var3, cw var4, de var5, float var6, float var7, float var8) {
        aju var9 = var3.c(var4);
        int var10 = var3.g(var4);
        if (!var2.a(var4, var5, var1) || var9 != ajz.br || all.b(var10)) {
            return false;
        }

        if (var3.C) {
            return true;
        }

        var3.a(var4, var10 + 4, 2);
        var3.f(var4, ajz.br);
        var1.b--;

        for (int var11 = 0; var11 < 16; var11++) {
            double var12 = var4.n() + (5.0F + g.nextFloat() * 6.0F) / 16.0F;
            double var14 = var4.o() + 0.8125F;
            double var16 = var4.p() + (5.0F + g.nextFloat() * 6.0F) / 16.0F;
            double var18 = 0.0;
            double var20 = 0.0;
            double var22 = 0.0;
            var3.a("smoke", var12, var14, var16, var18, var20, var22);
        }

        de var24 = de.b(var10 & 3);
        int var25 = 0;
        int var13 = 0;
        boolean var26 = false;
        boolean var15 = true;
        de var27 = var24.d();

        for (int var17 = -2; var17 <= 2; var17++) {
            cw var31 = var4.a(var27, var17);
            if (var3.c(var31) == ajz.br) {
                if (!all.b(var3.g(var31))) {
                    var15 = false;
                    break;
                }

                var13 = var17;
                if (!var26) {
                    var25 = var17;
                    var26 = true;
                }
            }
        }

        if (var15 && var13 == var25 + 2) {
            cw var28 = var4.a(var24, 4);

            for (int var32 = var25; var32 <= var13; var32++) {
                cw var19 = var28.a(var27, var32);
                if (var3.c(var19) != ajz.br || !all.b(var3.g(var19))) {
                    var15 = false;
                    break;
                }
            }

            for (int var33 = var25 - 1; var33 <= var13 + 1; var33 += 4) {
                var28 = var4.a(var27, var33);

                for (int var35 = 1; var35 <= 3; var35++) {
                    cw var37 = var28.a(var24, var35);
                    if (var3.c(var37) != ajz.br || !all.b(var3.g(var37))) {
                        var15 = false;
                        break;
                    }
                }
            }

            if (var15) {
                for (int var34 = var25; var34 <= var13; var34++) {
                    var28 = var4.a(var27, var34);

                    for (int var36 = 1; var36 <= 3; var36++) {
                        cw var38 = var28.a(var24, var36);
                        var3.d(var38, ajz.bq, 0, 2);
                    }
                }
            }
        }

        return true;
    }

    @Override
    public ado a(ado var1, ahn var2, zh var3) {
        bbe var4 = this.a(var2, var3, false);
        if (var4 != null && var4.a == bbf.b && var2.c(var4.a()) == ajz.br) {
            return var1;
        }

        if (!var2.C) {
            cw var5 = var2.a("Stronghold", new cw(var3));
            if (var5 != null) {
                zn var6 = new zn(var2, var3.s, var3.t + 1.62 - var3.L, var3.u);
                var6.a(var5);
                var2.d(var6);
                var2.a((ru)var3, "random.bow", 0.5F, 0.4F / (g.nextFloat() * 0.4F + 0.8F));
                var2.a(null, 1002, new cw(var3), 0);
                if (!var3.bE.d) {
                    var1.b--;
                }
            }
        }

        return var1;
    }
}

