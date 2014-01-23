import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brd extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((amm)var1, var2);
    }

    public boolean a(amm var1, cw var2) {
        int var3 = this.a.g(var2);
        int var4 = var3 & 7;
        boolean var5 = (var3 & 8) > 0;
        bpw var6 = bpw.a;
        boolean var7 = this.b();
        if (!var7) {
            this.a(this.b(ajz.e));
        }

        float var8 = 0.25F;
        float var9 = 0.1875F;
        float var10 = 0.1875F;
        if (var4 == 5) {
            this.a(0.5F - var9, 0.0, 0.5F - var8, 0.5F + var9, var10, 0.5F + var8);
        } else if (var4 == 6) {
            this.a(0.5F - var8, 0.0, 0.5F - var9, 0.5F + var8, var10, 0.5F + var9);
        } else if (var4 == 4) {
            this.a(0.5F - var9, 0.5F - var8, 1.0F - var10, 0.5F + var9, 0.5F + var8, 1.0);
        } else if (var4 == 3) {
            this.a(0.5F - var9, 0.5F - var8, 0.0, 0.5F + var9, 0.5F + var8, var10);
        } else if (var4 == 2) {
            this.a(1.0F - var10, 0.5F - var8, 0.5F - var9, 1.0, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 1) {
            this.a(0.0, 0.5F - var8, 0.5F - var9, var10, 0.5F + var8, 0.5F + var9);
        } else if (var4 == 0) {
            this.a(0.5F - var8, 1.0F - var10, 0.5F - var9, 0.5F + var8, 1.0, 0.5F + var9);
        } else if (var4 == 7) {
            this.a(0.5F - var9, 1.0F - var10, 0.5F - var8, 0.5F + var9, 1.0, 0.5F + var8);
        }

        this.c(var1, var2);
        if (!var7) {
            this.a();
        }

        var6.b(var1.c((ahw)this.a, var2));
        var6.b(1.0F, 1.0F, 1.0F);
        qu var11 = this.a(var1, de.a);
        if (this.b()) {
            var11 = this.b;
        }

        double var12 = var11.c();
        double var14 = var11.e();
        double var16 = var11.d();
        double var18 = var11.f();
        bbg[] var20 = new bbg[8];
        float var21 = 0.0625F;
        float var22 = 0.0625F;
        float var23 = 0.625F;
        var20[0] = new bbg(-var21, 0.0, -var22);
        var20[1] = new bbg(var21, 0.0, -var22);
        var20[2] = new bbg(var21, 0.0, var22);
        var20[3] = new bbg(-var21, 0.0, var22);
        var20[4] = new bbg(-var21, var23, -var22);
        var20[5] = new bbg(var21, var23, -var22);
        var20[6] = new bbg(var21, var23, var22);
        var20[7] = new bbg(-var21, var23, var22);
        double var24 = var2.n();
        double var26 = var2.o();
        double var28 = var2.p();

        for (int var30 = 0; var30 < 8; var30++) {
            if (var5) {
                var20[var30] = var20[var30].a(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].a((float) Math.PI * 2.0F / 9.0F);
            } else {
                var20[var30] = var20[var30].b(0.0, 0.0, 0.0625);
                var20[var30] = var20[var30].a((float) -Math.PI * 2.0F / 9.0F);
            }

            if (var4 == 0 || var4 == 7) {
                var20[var30] = var20[var30].c((float) Math.PI);
            }

            if (var4 == 6 || var4 == 0) {
                var20[var30] = var20[var30].b((float) (Math.PI / 2));
            }

            if (var4 > 0 && var4 < 5) {
                var20[var30] = var20[var30].a(0.0, 0.375, 0.0);
                var20[var30] = var20[var30].a((float) (Math.PI / 2));
                if (var4 == 4) {
                    var20[var30] = var20[var30].b(0.0F);
                }

                if (var4 == 3) {
                    var20[var30] = var20[var30].b((float) Math.PI);
                }

                if (var4 == 2) {
                    var20[var30] = var20[var30].b((float) (Math.PI / 2));
                }

                if (var4 == 1) {
                    var20[var30] = var20[var30].b((float) (-Math.PI / 2));
                }

                var20[var30] = var20[var30].b(var24 + 0.5, var26 + 0.5, var28 + 0.5);
            } else if (var4 != 0 && var4 != 7) {
                var20[var30] = var20[var30].b(var24 + 0.5, var26 + 0.125, var28 + 0.5);
            } else {
                var20[var30] = var20[var30].b(var24 + 0.5, var26 + 0.875, var28 + 0.5);
            }
        }

        bbg var35 = null;
        bbg var31 = null;
        bbg var32 = null;
        bbg var33 = null;

        for (int var34 = 0; var34 < 6; var34++) {
            if (var34 == 0) {
                var12 = var11.a(7.0);
                var14 = var11.b(6.0);
                var16 = var11.a(9.0);
                var18 = var11.b(8.0);
            } else if (var34 == 2) {
                var12 = var11.a(7.0);
                var14 = var11.b(6.0);
                var16 = var11.a(9.0);
                var18 = var11.f();
            }

            if (var34 == 0) {
                var35 = var20[0];
                var31 = var20[1];
                var32 = var20[2];
                var33 = var20[3];
            } else if (var34 == 1) {
                var35 = var20[7];
                var31 = var20[6];
                var32 = var20[5];
                var33 = var20[4];
            } else if (var34 == 2) {
                var35 = var20[1];
                var31 = var20[0];
                var32 = var20[4];
                var33 = var20[5];
            } else if (var34 == 3) {
                var35 = var20[2];
                var31 = var20[1];
                var32 = var20[5];
                var33 = var20[6];
            } else if (var34 == 4) {
                var35 = var20[3];
                var31 = var20[2];
                var32 = var20[6];
                var33 = var20[7];
            } else if (var34 == 5) {
                var35 = var20[0];
                var31 = var20[3];
                var32 = var20[7];
                var33 = var20[4];
            }

            var6.a(var35.a, var35.b, var35.c, var12, var18);
            var6.a(var31.a, var31.b, var31.c, var16, var18);
            var6.a(var32.a, var32.b, var32.c, var16, var14);
            var6.a(var33.a, var33.b, var33.c, var12, var14);
        }

        return true;
    }
}

