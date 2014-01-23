import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brr extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aox)var1, var2);
    }

    private boolean a(aox var1, cw var2) {
        int var3 = this.a.T();
        bpw var4 = bpw.a;
        var4.b(var1.c((ahw)this.a, var2));
        int var5 = var1.d(this.a, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var4.b(var6, var7, var8);
        qu var67;
        qu var68;
        if (this.b()) {
            var67 = this.b;
            var68 = this.b;
        } else {
            int var69 = this.a.g(var2);
            var67 = this.a(var1, de.a, var69);
            var68 = var1.h();
        }

        double var70 = var67.c();
        double var13 = var67.a(8.0);
        double var15 = var67.d();
        double var17 = var67.e();
        double var19 = var67.f();
        double var21 = var68.a(7.0);
        double var23 = var68.a(9.0);
        double var25 = var68.e();
        double var27 = var68.b(8.0);
        double var29 = var68.f();
        double var31 = var2.n();
        double var33 = var2.o();
        double var35 = var2.p();
        double var37 = var31;
        double var39 = var31 + 0.5;
        double var41 = var31 + 1.0;
        double var43 = var35;
        double var45 = var35 + 0.5;
        double var47 = var35 + 1.0;
        double var49 = var31 + 0.5 - 0.0625;
        double var51 = var31 + 0.5 + 0.0625;
        double var53 = var35 + 0.5 - 0.0625;
        double var55 = var35 + 0.5 + 0.0625;
        boolean var57 = var1.a(this.a.c(var2.c()));
        boolean var58 = var1.a(this.a.c(var2.d()));
        boolean var59 = var1.a(this.a.c(var2.e()));
        boolean var60 = var1.a(this.a.c(var2.f()));
        boolean var61 = var1.a(this.a, var2.a(), de.b);
        boolean var62 = var1.a(this.a, var2.b(), de.a);
        double var63 = 0.01;
        double var65 = 0.005;
        if ((!var59 || !var60) && (var59 || var60 || var57 || var58)) {
            if (var59) {
                var4.a(var37, var33 + 1.0, var45, var70, var17);
                var4.a(var37, var33 + 0.0, var45, var70, var19);
                var4.a(var39, var33 + 0.0, var45, var13, var19);
                var4.a(var39, var33 + 1.0, var45, var13, var17);
                var4.a(var39, var33 + 1.0, var45, var70, var17);
                var4.a(var39, var33 + 0.0, var45, var70, var19);
                var4.a(var37, var33 + 0.0, var45, var13, var19);
                var4.a(var37, var33 + 1.0, var45, var13, var17);
                if (!var58 && !var57) {
                    var4.a(var39, var33 + 1.0, var55, var21, var25);
                    var4.a(var39, var33 + 0.0, var55, var21, var29);
                    var4.a(var39, var33 + 0.0, var53, var23, var29);
                    var4.a(var39, var33 + 1.0, var53, var23, var25);
                    var4.a(var39, var33 + 1.0, var53, var21, var25);
                    var4.a(var39, var33 + 0.0, var53, var21, var29);
                    var4.a(var39, var33 + 0.0, var55, var23, var29);
                    var4.a(var39, var33 + 1.0, var55, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.a.d(var2.e().a())) {
                    var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var62 || var33 > 1.0 && this.a.d(var2.e().b())) {
                    var4.a(var37, var33 - 0.01, var55, var23, var27);
                    var4.a(var39, var33 - 0.01, var55, var23, var29);
                    var4.a(var39, var33 - 0.01, var53, var21, var29);
                    var4.a(var37, var33 - 0.01, var53, var21, var27);
                    var4.a(var39, var33 - 0.01, var55, var23, var27);
                    var4.a(var37, var33 - 0.01, var55, var23, var29);
                    var4.a(var37, var33 - 0.01, var53, var21, var29);
                    var4.a(var39, var33 - 0.01, var53, var21, var27);
                }
            } else if (var60) {
                var4.a(var39, var33 + 1.0, var45, var13, var17);
                var4.a(var39, var33 + 0.0, var45, var13, var19);
                var4.a(var41, var33 + 0.0, var45, var15, var19);
                var4.a(var41, var33 + 1.0, var45, var15, var17);
                var4.a(var41, var33 + 1.0, var45, var13, var17);
                var4.a(var41, var33 + 0.0, var45, var13, var19);
                var4.a(var39, var33 + 0.0, var45, var15, var19);
                var4.a(var39, var33 + 1.0, var45, var15, var17);
                if (!var58 && !var57) {
                    var4.a(var39, var33 + 1.0, var53, var21, var25);
                    var4.a(var39, var33 + 0.0, var53, var21, var29);
                    var4.a(var39, var33 + 0.0, var55, var23, var29);
                    var4.a(var39, var33 + 1.0, var55, var23, var25);
                    var4.a(var39, var33 + 1.0, var55, var21, var25);
                    var4.a(var39, var33 + 0.0, var55, var21, var29);
                    var4.a(var39, var33 + 0.0, var53, var23, var29);
                    var4.a(var39, var33 + 1.0, var53, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.a.d(var2.f().a())) {
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.a.d(var2.f().b())) {
                    var4.a(var39, var33 - 0.01, var55, var23, var25);
                    var4.a(var41, var33 - 0.01, var55, var23, var27);
                    var4.a(var41, var33 - 0.01, var53, var21, var27);
                    var4.a(var39, var33 - 0.01, var53, var21, var25);
                    var4.a(var41, var33 - 0.01, var55, var23, var25);
                    var4.a(var39, var33 - 0.01, var55, var23, var27);
                    var4.a(var39, var33 - 0.01, var53, var21, var27);
                    var4.a(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        } else {
            var4.a(var37, var33 + 1.0, var45, var70, var17);
            var4.a(var37, var33 + 0.0, var45, var70, var19);
            var4.a(var41, var33 + 0.0, var45, var15, var19);
            var4.a(var41, var33 + 1.0, var45, var15, var17);
            var4.a(var41, var33 + 1.0, var45, var70, var17);
            var4.a(var41, var33 + 0.0, var45, var70, var19);
            var4.a(var37, var33 + 0.0, var45, var15, var19);
            var4.a(var37, var33 + 1.0, var45, var15, var17);
            if (var61) {
                var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var29);
                var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var25);
                var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var25);
                var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.a.d(var2.e().a())) {
                    var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var37, var33 + 1.0 + 0.01, var55, var23, var29);
                    var4.a(var37, var33 + 1.0 + 0.01, var53, var21, var29);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                }

                if (var33 < var3 - 1 && this.a.d(var2.f().a())) {
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var25);
                    var4.a(var41, var33 + 1.0 + 0.01, var55, var23, var25);
                    var4.a(var39, var33 + 1.0 + 0.01, var55, var23, var27);
                    var4.a(var39, var33 + 1.0 + 0.01, var53, var21, var27);
                    var4.a(var41, var33 + 1.0 + 0.01, var53, var21, var25);
                }
            }

            if (var62) {
                var4.a(var37, var33 - 0.01, var55, var23, var29);
                var4.a(var41, var33 - 0.01, var55, var23, var25);
                var4.a(var41, var33 - 0.01, var53, var21, var25);
                var4.a(var37, var33 - 0.01, var53, var21, var29);
                var4.a(var41, var33 - 0.01, var55, var23, var29);
                var4.a(var37, var33 - 0.01, var55, var23, var25);
                var4.a(var37, var33 - 0.01, var53, var21, var25);
                var4.a(var41, var33 - 0.01, var53, var21, var29);
            } else {
                if (var33 > 1.0 && this.a.d(var2.e().b())) {
                    var4.a(var37, var33 - 0.01, var55, var23, var27);
                    var4.a(var39, var33 - 0.01, var55, var23, var29);
                    var4.a(var39, var33 - 0.01, var53, var21, var29);
                    var4.a(var37, var33 - 0.01, var53, var21, var27);
                    var4.a(var39, var33 - 0.01, var55, var23, var27);
                    var4.a(var37, var33 - 0.01, var55, var23, var29);
                    var4.a(var37, var33 - 0.01, var53, var21, var29);
                    var4.a(var39, var33 - 0.01, var53, var21, var27);
                }

                if (var33 > 1.0 && this.a.d(var2.f().b())) {
                    var4.a(var39, var33 - 0.01, var55, var23, var25);
                    var4.a(var41, var33 - 0.01, var55, var23, var27);
                    var4.a(var41, var33 - 0.01, var53, var21, var27);
                    var4.a(var39, var33 - 0.01, var53, var21, var25);
                    var4.a(var41, var33 - 0.01, var55, var23, var25);
                    var4.a(var39, var33 - 0.01, var55, var23, var27);
                    var4.a(var39, var33 - 0.01, var53, var21, var27);
                    var4.a(var41, var33 - 0.01, var53, var21, var25);
                }
            }
        }

        if ((!var57 || !var58) && (var59 || var60 || var57 || var58)) {
            if (var57) {
                var4.a(var39, var33 + 1.0, var43, var70, var17);
                var4.a(var39, var33 + 0.0, var43, var70, var19);
                var4.a(var39, var33 + 0.0, var45, var13, var19);
                var4.a(var39, var33 + 1.0, var45, var13, var17);
                var4.a(var39, var33 + 1.0, var45, var70, var17);
                var4.a(var39, var33 + 0.0, var45, var70, var19);
                var4.a(var39, var33 + 0.0, var43, var13, var19);
                var4.a(var39, var33 + 1.0, var43, var13, var17);
                if (!var60 && !var59) {
                    var4.a(var49, var33 + 1.0, var45, var21, var25);
                    var4.a(var49, var33 + 0.0, var45, var21, var29);
                    var4.a(var51, var33 + 0.0, var45, var23, var29);
                    var4.a(var51, var33 + 1.0, var45, var23, var25);
                    var4.a(var51, var33 + 1.0, var45, var21, var25);
                    var4.a(var51, var33 + 0.0, var45, var21, var29);
                    var4.a(var49, var33 + 0.0, var45, var23, var29);
                    var4.a(var49, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.a.d(var2.c().a())) {
                    var4.a(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var62 || var33 > 1.0 && this.a.d(var2.c().b())) {
                    var4.a(var49, var33 - 0.005, var43, var23, var25);
                    var4.a(var49, var33 - 0.005, var45, var23, var27);
                    var4.a(var51, var33 - 0.005, var45, var21, var27);
                    var4.a(var51, var33 - 0.005, var43, var21, var25);
                    var4.a(var49, var33 - 0.005, var45, var23, var25);
                    var4.a(var49, var33 - 0.005, var43, var23, var27);
                    var4.a(var51, var33 - 0.005, var43, var21, var27);
                    var4.a(var51, var33 - 0.005, var45, var21, var25);
                }
            } else if (var58) {
                var4.a(var39, var33 + 1.0, var45, var13, var17);
                var4.a(var39, var33 + 0.0, var45, var13, var19);
                var4.a(var39, var33 + 0.0, var47, var15, var19);
                var4.a(var39, var33 + 1.0, var47, var15, var17);
                var4.a(var39, var33 + 1.0, var47, var13, var17);
                var4.a(var39, var33 + 0.0, var47, var13, var19);
                var4.a(var39, var33 + 0.0, var45, var15, var19);
                var4.a(var39, var33 + 1.0, var45, var15, var17);
                if (!var60 && !var59) {
                    var4.a(var51, var33 + 1.0, var45, var21, var25);
                    var4.a(var51, var33 + 0.0, var45, var21, var29);
                    var4.a(var49, var33 + 0.0, var45, var23, var29);
                    var4.a(var49, var33 + 1.0, var45, var23, var25);
                    var4.a(var49, var33 + 1.0, var45, var21, var25);
                    var4.a(var49, var33 + 0.0, var45, var21, var29);
                    var4.a(var51, var33 + 0.0, var45, var23, var29);
                    var4.a(var51, var33 + 1.0, var45, var23, var25);
                }

                if (var61 || var33 < var3 - 1 && this.a.d(var2.d().a())) {
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }

                if (var62 || var33 > 1.0 && this.a.d(var2.d().b())) {
                    var4.a(var49, var33 - 0.005, var45, var21, var27);
                    var4.a(var49, var33 - 0.005, var47, var21, var29);
                    var4.a(var51, var33 - 0.005, var47, var23, var29);
                    var4.a(var51, var33 - 0.005, var45, var23, var27);
                    var4.a(var49, var33 - 0.005, var47, var21, var27);
                    var4.a(var49, var33 - 0.005, var45, var21, var29);
                    var4.a(var51, var33 - 0.005, var45, var23, var29);
                    var4.a(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        } else {
            var4.a(var39, var33 + 1.0, var47, var70, var17);
            var4.a(var39, var33 + 0.0, var47, var70, var19);
            var4.a(var39, var33 + 0.0, var43, var15, var19);
            var4.a(var39, var33 + 1.0, var43, var15, var17);
            var4.a(var39, var33 + 1.0, var43, var70, var17);
            var4.a(var39, var33 + 0.0, var43, var70, var19);
            var4.a(var39, var33 + 0.0, var47, var15, var19);
            var4.a(var39, var33 + 1.0, var47, var15, var17);
            if (var61) {
                var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                var4.a(var51, var33 + 1.0 + 0.005, var43, var23, var25);
                var4.a(var49, var33 + 1.0 + 0.005, var43, var21, var25);
                var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                var4.a(var51, var33 + 1.0 + 0.005, var43, var23, var29);
                var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var25);
                var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var25);
                var4.a(var49, var33 + 1.0 + 0.005, var43, var21, var29);
            } else {
                if (var33 < var3 - 1 && this.a.d(var2.c().a())) {
                    var4.a(var49, var33 + 1.0 + 0.005, var43, var23, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var43, var21, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var23, var25);
                    var4.a(var49, var33 + 1.0 + 0.005, var43, var23, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var43, var21, var27);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var21, var25);
                }

                if (var33 < var3 - 1 && this.a.d(var2.d().a())) {
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var21, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var23, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var47, var21, var27);
                    var4.a(var49, var33 + 1.0 + 0.005, var45, var21, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var45, var23, var29);
                    var4.a(var51, var33 + 1.0 + 0.005, var47, var23, var27);
                }
            }

            if (var62) {
                var4.a(var51, var33 - 0.005, var47, var23, var29);
                var4.a(var51, var33 - 0.005, var43, var23, var25);
                var4.a(var49, var33 - 0.005, var43, var21, var25);
                var4.a(var49, var33 - 0.005, var47, var21, var29);
                var4.a(var51, var33 - 0.005, var43, var23, var29);
                var4.a(var51, var33 - 0.005, var47, var23, var25);
                var4.a(var49, var33 - 0.005, var47, var21, var25);
                var4.a(var49, var33 - 0.005, var43, var21, var29);
            } else {
                if (var33 > 1.0 && this.a.d(var2.c().b())) {
                    var4.a(var49, var33 - 0.005, var43, var23, var25);
                    var4.a(var49, var33 - 0.005, var45, var23, var27);
                    var4.a(var51, var33 - 0.005, var45, var21, var27);
                    var4.a(var51, var33 - 0.005, var43, var21, var25);
                    var4.a(var49, var33 - 0.005, var45, var23, var25);
                    var4.a(var49, var33 - 0.005, var43, var23, var27);
                    var4.a(var51, var33 - 0.005, var43, var21, var27);
                    var4.a(var51, var33 - 0.005, var45, var21, var25);
                }

                if (var33 > 1.0 && this.a.d(var2.d().b())) {
                    var4.a(var49, var33 - 0.005, var45, var21, var27);
                    var4.a(var49, var33 - 0.005, var47, var21, var29);
                    var4.a(var51, var33 - 0.005, var47, var23, var29);
                    var4.a(var51, var33 - 0.005, var45, var23, var27);
                    var4.a(var49, var33 - 0.005, var47, var21, var27);
                    var4.a(var49, var33 - 0.005, var45, var21, var29);
                    var4.a(var51, var33 - 0.005, var45, var23, var29);
                    var4.a(var51, var33 - 0.005, var47, var23, var27);
                }
            }
        }

        return true;
    }
}

