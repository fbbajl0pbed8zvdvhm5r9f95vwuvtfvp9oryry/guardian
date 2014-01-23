import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqx extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((als)var1, var2);
    }

    public boolean a(als var1, cw var2) {
        bpw var3 = bpw.a;
        qu var4 = var1.c(0);
        qu var5 = var1.c(1);
        qu var6 = var4;
        if (this.b()) {
            var6 = this.b;
        }

        var3.b(1.0F, 1.0F, 1.0F);
        var3.b(var1.c((ahw)this.a, var2));
        double var7 = var6.c();
        double var9 = var6.e();
        double var11 = var6.d();
        double var13 = var6.f();
        float var15 = 1.4F;
        int var16 = var2.n();
        int var17 = var2.o();
        int var18 = var2.p();
        if (!ahn.a(this.a, var2.b()) && !ajz.ab.e(this.a, var2.b())) {
            float var66 = 0.2F;
            float var20 = 0.0625F;
            if ((var16 + var17 + var18 & 1) == 1) {
                var6 = var5;
                var7 = var6.c();
                var9 = var6.e();
                var11 = var6.d();
                var13 = var6.f();
            }

            if ((var16 / 2 + var17 / 2 + var18 / 2 & 1) == 1) {
                double var68 = var11;
                var11 = var7;
                var7 = var68;
            }

            if (ajz.ab.e(this.a, var2.e())) {
                var3.a(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.a(var16 + var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.a(var16 + var66, var17 + var15 + var20, var18 + 1, var11, var9);
            }

            if (ajz.ab.e(this.a, var2.f())) {
                var3.a(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
                var3.a(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.a(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.a(var16 + 1 - var66, var17 + var15 + var20, var18 + 1, var11, var9);
                var3.a(var16 + 1 - 0, var17 + 0 + var20, var18 + 1, var11, var13);
                var3.a(var16 + 1 - 0, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + 1 - var66, var17 + var15 + var20, var18 + 0, var7, var9);
            }

            if (ajz.ab.e(this.a, var2.c())) {
                var3.a(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.a(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.a(var16 + 1, var17 + var15 + var20, var18 + var66, var7, var9);
                var3.a(var16 + 1, var17 + 0 + var20, var18 + 0, var7, var13);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 0, var11, var13);
                var3.a(var16 + 0, var17 + var15 + var20, var18 + var66, var11, var9);
            }

            if (ajz.ab.e(this.a, var2.d())) {
                var3.a(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
                var3.a(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.a(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.a(var16 + 0, var17 + var15 + var20, var18 + 1 - var66, var11, var9);
                var3.a(var16 + 0, var17 + 0 + var20, var18 + 1 - 0, var11, var13);
                var3.a(var16 + 1, var17 + 0 + var20, var18 + 1 - 0, var7, var13);
                var3.a(var16 + 1, var17 + var15 + var20, var18 + 1 - var66, var7, var9);
            }

            if (ajz.ab.e(this.a, var2.a())) {
                double var69 = var16 + 0.5 + 0.5;
                double var71 = var16 + 0.5 - 0.5;
                double var73 = var18 + 0.5 + 0.5;
                double var75 = var18 + 0.5 - 0.5;
                double var77 = var16 + 0.5 - 0.5;
                double var79 = var16 + 0.5 + 0.5;
                double var81 = var18 + 0.5 - 0.5;
                double var35 = var18 + 0.5 + 0.5;
                var6 = var4;
                var7 = var6.c();
                var9 = var6.e();
                var11 = var6.d();
                var13 = var6.f();
                var17++;
                var15 = -0.2F;
                if ((var16 + var17 + var18 & 1) == 0) {
                    var3.a(var77, var17 + var15, var18 + 0, var11, var9);
                    var3.a(var69, var17 + 0, var18 + 0, var11, var13);
                    var3.a(var69, var17 + 0, var18 + 1, var7, var13);
                    var3.a(var77, var17 + var15, var18 + 1, var7, var9);
                    var6 = var5;
                    var7 = var6.c();
                    var9 = var6.e();
                    var11 = var6.d();
                    var13 = var6.f();
                    var3.a(var79, var17 + var15, var18 + 1, var11, var9);
                    var3.a(var71, var17 + 0, var18 + 1, var11, var13);
                    var3.a(var71, var17 + 0, var18 + 0, var7, var13);
                    var3.a(var79, var17 + var15, var18 + 0, var7, var9);
                } else {
                    var3.a(var16 + 0, var17 + var15, var35, var11, var9);
                    var3.a(var16 + 0, var17 + 0, var75, var11, var13);
                    var3.a(var16 + 1, var17 + 0, var75, var7, var13);
                    var3.a(var16 + 1, var17 + var15, var35, var7, var9);
                    var6 = var5;
                    var7 = var6.c();
                    var9 = var6.e();
                    var11 = var6.d();
                    var13 = var6.f();
                    var3.a(var16 + 1, var17 + var15, var81, var11, var9);
                    var3.a(var16 + 1, var17 + 0, var73, var11, var13);
                    var3.a(var16 + 0, var17 + 0, var73, var7, var13);
                    var3.a(var16 + 0, var17 + var15, var81, var7, var9);
                }
            }
        } else {
            double var19 = var16 + 0.5 + 0.2;
            double var21 = var16 + 0.5 - 0.2;
            double var23 = var18 + 0.5 + 0.2;
            double var25 = var18 + 0.5 - 0.2;
            double var27 = var16 + 0.5 - 0.3;
            double var29 = var16 + 0.5 + 0.3;
            double var31 = var18 + 0.5 - 0.3;
            double var33 = var18 + 0.5 + 0.3;
            var3.a(var27, var17 + var15, var18 + 1, var11, var9);
            var3.a(var19, var17 + 0, var18 + 1, var11, var13);
            var3.a(var19, var17 + 0, var18 + 0, var7, var13);
            var3.a(var27, var17 + var15, var18 + 0, var7, var9);
            var3.a(var29, var17 + var15, var18 + 0, var11, var9);
            var3.a(var21, var17 + 0, var18 + 0, var11, var13);
            var3.a(var21, var17 + 0, var18 + 1, var7, var13);
            var3.a(var29, var17 + var15, var18 + 1, var7, var9);
            var6 = var5;
            var7 = var6.c();
            var9 = var6.e();
            var11 = var6.d();
            var13 = var6.f();
            var3.a(var16 + 1, var17 + var15, var33, var11, var9);
            var3.a(var16 + 1, var17 + 0, var25, var11, var13);
            var3.a(var16 + 0, var17 + 0, var25, var7, var13);
            var3.a(var16 + 0, var17 + var15, var33, var7, var9);
            var3.a(var16 + 0, var17 + var15, var31, var11, var9);
            var3.a(var16 + 0, var17 + 0, var23, var11, var13);
            var3.a(var16 + 1, var17 + 0, var23, var7, var13);
            var3.a(var16 + 1, var17 + var15, var31, var7, var9);
            var19 = var16 + 0.5 - 0.5;
            var21 = var16 + 0.5 + 0.5;
            var23 = var18 + 0.5 - 0.5;
            var25 = var18 + 0.5 + 0.5;
            var27 = var16 + 0.5 - 0.4;
            var29 = var16 + 0.5 + 0.4;
            var31 = var18 + 0.5 - 0.4;
            var33 = var18 + 0.5 + 0.4;
            var3.a(var27, var17 + var15, var18 + 0, var7, var9);
            var3.a(var19, var17 + 0, var18 + 0, var7, var13);
            var3.a(var19, var17 + 0, var18 + 1, var11, var13);
            var3.a(var27, var17 + var15, var18 + 1, var11, var9);
            var3.a(var29, var17 + var15, var18 + 1, var7, var9);
            var3.a(var21, var17 + 0, var18 + 1, var7, var13);
            var3.a(var21, var17 + 0, var18 + 0, var11, var13);
            var3.a(var29, var17 + var15, var18 + 0, var11, var9);
            var6 = var4;
            var7 = var6.c();
            var9 = var6.e();
            var11 = var6.d();
            var13 = var6.f();
            var3.a(var16 + 0, var17 + var15, var33, var7, var9);
            var3.a(var16 + 0, var17 + 0, var25, var7, var13);
            var3.a(var16 + 1, var17 + 0, var25, var11, var13);
            var3.a(var16 + 1, var17 + var15, var33, var11, var9);
            var3.a(var16 + 1, var17 + var15, var31, var7, var9);
            var3.a(var16 + 1, var17 + 0, var23, var7, var13);
            var3.a(var16 + 0, var17 + 0, var23, var11, var13);
            var3.a(var16 + 0, var17 + var15, var31, var11, var9);
        }

        return true;
    }
}

