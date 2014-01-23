import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brf extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((amo)var1, var2);
    }

    public boolean a(amo var1, cw var2) {
        bpw var3 = bpw.a;
        int var4 = var1.d(this.a, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        boolean var8 = var1.a(this.a, var2.a(), de.b);
        boolean var9 = var1.a(this.a, var2.b(), de.a);
        boolean[] var10 = new boolean[]{
            var1.a(this.a, var2.c(), de.c), var1.a(this.a, var2.d(), de.d), var1.a(this.a, var2.e(), de.e), var1.a(this.a, var2.f(), de.f)
        };
        if (!var8 && !var9 && !var10[0] && !var10[1] && !var10[2] && !var10[3]) {
            return false;
        }

        boolean var11 = false;
        float var12 = 0.5F;
        float var13 = 1.0F;
        float var14 = 0.8F;
        float var15 = 0.6F;
        double var16 = 0.0;
        double var18 = 1.0;
        ayc var20 = var1.o();
        int var21 = this.a.g(var2);
        double var22 = this.a(var2, var20);
        double var24 = this.a(var2.d(), var20);
        double var26 = this.a(var2.f().d(), var20);
        double var28 = this.a(var2.f(), var20);
        double var30 = var2.n();
        double var32 = var2.o();
        double var34 = var2.p();
        double var36 = 0.001F;
        if (this.e || var8) {
            var11 = true;
            qu var38 = this.a(var1, de.b, var21);
            float var39 = (float)amo.a(this.a, var2, var20);
            if (var39 > -999.0F) {
                var38 = this.a(var1, de.c, var21);
            }

            var22 -= var36;
            var24 -= var36;
            var26 -= var36;
            var28 -= var36;
            double var40;
            double var42;
            double var44;
            double var46;
            double var48;
            double var50;
            double var52;
            double var54;
            if (var39 < -999.0F) {
                var40 = var38.a(0.0);
                var48 = var38.b(0.0);
                var42 = var40;
                var50 = var38.b(16.0);
                var44 = var38.a(16.0);
                var52 = var50;
                var46 = var44;
                var54 = var48;
            } else {
                float var56 = py.a(var39) * 0.25F;
                float var57 = py.b(var39) * 0.25F;
                float var58 = 8.0F;
                var40 = var38.a(8.0F + (-var57 - var56) * 16.0F);
                var48 = var38.b(8.0F + (-var57 + var56) * 16.0F);
                var42 = var38.a(8.0F + (-var57 + var56) * 16.0F);
                var50 = var38.b(8.0F + (var57 + var56) * 16.0F);
                var44 = var38.a(8.0F + (var57 + var56) * 16.0F);
                var52 = var38.b(8.0F + (var57 - var56) * 16.0F);
                var46 = var38.a(8.0F + (var57 - var56) * 16.0F);
                var54 = var38.b(8.0F + (-var57 - var56) * 16.0F);
            }

            var3.b(var1.c(this.a, var2));
            var3.b(var13 * var5, var13 * var6, var13 * var7);
            var3.a(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.a(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
            var3.a(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.a(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.a(var30 + 0.0, var32 + var22, var34 + 0.0, var40, var48);
            var3.a(var30 + 1.0, var32 + var28, var34 + 0.0, var46, var54);
            var3.a(var30 + 1.0, var32 + var26, var34 + 1.0, var44, var52);
            var3.a(var30 + 0.0, var32 + var24, var34 + 1.0, var42, var50);
        }

        if (this.e || var9) {
            var3.b(var1.c(this.a, var2.b()));
            var3.b(var12, var12, var12);
            this.a(var1, var30, var32 + var36, var34, this.a(var1, de.a));
            var11 = true;
        }

        for (int var61 = 0; var61 < 4; var61++) {
            int var62 = 0;
            int var63 = 0;
            if (var61 == 0) {
                var63--;
            }

            if (var61 == 1) {
                var63++;
            }

            if (var61 == 2) {
                var62--;
            }

            if (var61 == 3) {
                var62++;
            }

            cw var41 = var2.a(var62, 0, var63);
            qu var64 = this.a(var1, de.a(var61 + 2), var21);
            if (this.e || var10[var61]) {
                double var43;
                double var45;
                double var47;
                double var49;
                double var51;
                double var53;
                if (var61 == 0) {
                    var43 = var22;
                    var45 = var28;
                    var47 = var30;
                    var51 = var30 + 1.0;
                    var49 = var34 + var36;
                    var53 = var34 + var36;
                } else if (var61 == 1) {
                    var43 = var26;
                    var45 = var24;
                    var47 = var30 + 1.0;
                    var51 = var30;
                    var49 = var34 + 1.0 - var36;
                    var53 = var34 + 1.0 - var36;
                } else if (var61 == 2) {
                    var43 = var24;
                    var45 = var22;
                    var47 = var30 + var36;
                    var51 = var30 + var36;
                    var49 = var34 + 1.0;
                    var53 = var34;
                } else {
                    var43 = var28;
                    var45 = var26;
                    var47 = var30 + 1.0 - var36;
                    var51 = var30 + 1.0 - var36;
                    var49 = var34;
                    var53 = var34 + 1.0;
                }

                var11 = true;
                float var55 = var64.a(0.0);
                float var65 = var64.a(8.0);
                float var66 = var64.b((1.0 - var43) * 16.0 * 0.5);
                float var67 = var64.b((1.0 - var45) * 16.0 * 0.5);
                float var59 = var64.b(8.0);
                var3.b(var1.c(this.a, var41));
                float var60 = 1.0F;
                var60 *= var61 < 2 ? var14 : var15;
                var3.b(var13 * var60 * var5, var13 * var60 * var6, var13 * var60 * var7);
                var3.a(var47, var32 + var43, var49, var55, var66);
                var3.a(var51, var32 + var45, var53, var65, var67);
                var3.a(var51, var32 + 0.0, var53, var65, var59);
                var3.a(var47, var32 + 0.0, var49, var55, var59);
                var3.a(var47, var32 + 0.0, var49, var55, var59);
                var3.a(var51, var32 + 0.0, var53, var65, var59);
                var3.a(var51, var32 + var45, var53, var65, var67);
                var3.a(var47, var32 + var43, var49, var55, var66);
            }
        }

        this.j = var16;
        this.k = var18;
        return var11;
    }

    private float a(cw var1, ayc var2) {
        int var3 = 0;
        float var4 = 0.0F;

        for (int var5 = 0; var5 < 4; var5++) {
            cw var6 = var1.a(-(var5 & 1), 0, -(var5 >> 1 & 1));
            if (this.a.c(var6.a()).o() == var2) {
                return 1.0F;
            }

            ayc var7 = this.a.c(var6).o();
            if (var7 == var2) {
                int var8 = this.a.g(var6);
                if (var8 >= 8 || var8 == 0) {
                    var4 += amo.b(var8) * 10.0F;
                    var3 += 10;
                }

                var4 += amo.b(var8);
                var3++;
            } else if (!var7.a()) {
                var4++;
                var3++;
            }
        }

        return 1.0F - var4 / var3;
    }
}

