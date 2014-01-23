import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqt extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ant)var1, var2);
    }

    public boolean a(ant var1, cw var2) {
        bpw var3 = bpw.a;
        int var4 = this.a.g(var2);
        qu var5 = ant.e("cross");
        qu var6 = ant.e("line");
        qu var7 = ant.e("cross_overlay");
        qu var8 = ant.e("line_overlay");
        var3.b(var1.c(this.a, var2));
        float var9 = var4 / 15.0F;
        float var10 = var9 * 0.6F + 0.4F;
        if (var4 == 0) {
            var10 = 0.3F;
        }

        float var11 = var9 * var9 * 0.7F - 0.5F;
        float var12 = var9 * var9 * 0.6F - 0.7F;
        if (var11 < 0.0F) {
            var11 = 0.0F;
        }

        if (var12 < 0.0F) {
            var12 = 0.0F;
        }

        var3.b(var10, var11, var12);
        double var13 = 0.015625;
        double var15 = 0.015625;
        cw var17 = var2.e();
        cw var18 = var2.f();
        cw var19 = var2.c();
        cw var20 = var2.d();
        boolean var21 = ant.f(this.a, var17, de.e) || !this.a.c(var17).q() && ant.e(this.a, var17.b());
        boolean var22 = ant.f(this.a, var18, de.f) || !this.a.c(var18).q() && ant.e(this.a, var18.b());
        boolean var23 = ant.f(this.a, var19, de.c) || !this.a.c(var19).q() && ant.e(this.a, var19.b());
        boolean var24 = ant.f(this.a, var20, de.d) || !this.a.c(var20).q() && ant.e(this.a, var20.b());
        if (!this.a.c(var2.a()).q()) {
            if (this.a.c(var17).q() && ant.e(this.a, var17.a())) {
                var21 = true;
            }

            if (this.a.c(var18).q() && ant.e(this.a, var18.a())) {
                var22 = true;
            }

            if (this.a.c(var19).q() && ant.e(this.a, var19.a())) {
                var23 = true;
            }

            if (this.a.c(var20).q() && ant.e(this.a, var20.a())) {
                var24 = true;
            }
        }

        float var25 = var2.n();
        float var26 = var2.o();
        float var27 = var2.p();
        float var28 = var25 + 0.0F;
        float var29 = var25 + 1.0F;
        float var30 = var27 + 0.0F;
        float var31 = var27 + 1.0F;
        byte var32 = 0;
        if ((var21 || var22) && !var23 && !var24) {
            var32 = 1;
        }

        if ((var23 || var24) && !var22 && !var21) {
            var32 = 2;
        }

        if (var32 == 0) {
            byte var33 = 0;
            byte var34 = 0;
            byte var35 = 16;
            byte var36 = 16;
            byte var37 = 5;
            if (!var21) {
                var28 += 0.3125F;
            }

            if (!var21) {
                var33 += 5;
            }

            if (!var22) {
                var29 -= 0.3125F;
            }

            if (!var22) {
                var35 -= 5;
            }

            if (!var23) {
                var30 += 0.3125F;
            }

            if (!var23) {
                var34 += 5;
            }

            if (!var24) {
                var31 -= 0.3125F;
            }

            if (!var24) {
                var36 -= 5;
            }

            var3.a(var29, var26 + 0.015625, var31, var5.a(var35), var5.b(var36));
            var3.a(var29, var26 + 0.015625, var30, var5.a(var35), var5.b(var34));
            var3.a(var28, var26 + 0.015625, var30, var5.a(var33), var5.b(var34));
            var3.a(var28, var26 + 0.015625, var31, var5.a(var33), var5.b(var36));
            var3.b(1.0F, 1.0F, 1.0F);
            var3.a(var29, var26 + 0.015625, var31, var7.a(var35), var7.b(var36));
            var3.a(var29, var26 + 0.015625, var30, var7.a(var35), var7.b(var34));
            var3.a(var28, var26 + 0.015625, var30, var7.a(var33), var7.b(var34));
            var3.a(var28, var26 + 0.015625, var31, var7.a(var33), var7.b(var36));
        } else if (var32 == 1) {
            var3.a(var29, var26 + 0.015625, var31, var6.d(), var6.f());
            var3.a(var29, var26 + 0.015625, var30, var6.d(), var6.e());
            var3.a(var28, var26 + 0.015625, var30, var6.c(), var6.e());
            var3.a(var28, var26 + 0.015625, var31, var6.c(), var6.f());
            var3.b(1.0F, 1.0F, 1.0F);
            var3.a(var29, var26 + 0.015625, var31, var8.d(), var8.f());
            var3.a(var29, var26 + 0.015625, var30, var8.d(), var8.e());
            var3.a(var28, var26 + 0.015625, var30, var8.c(), var8.e());
            var3.a(var28, var26 + 0.015625, var31, var8.c(), var8.f());
        } else {
            var3.a(var29, var26 + 0.015625, var31, var6.d(), var6.f());
            var3.a(var29, var26 + 0.015625, var30, var6.c(), var6.f());
            var3.a(var28, var26 + 0.015625, var30, var6.c(), var6.e());
            var3.a(var28, var26 + 0.015625, var31, var6.d(), var6.e());
            var3.b(1.0F, 1.0F, 1.0F);
            var3.a(var29, var26 + 0.015625, var31, var8.d(), var8.f());
            var3.a(var29, var26 + 0.015625, var30, var8.c(), var8.f());
            var3.a(var28, var26 + 0.015625, var30, var8.c(), var8.e());
            var3.a(var28, var26 + 0.015625, var31, var8.d(), var8.e());
        }

        if (!this.a.c(var2.a()).q()) {
            float var38 = 0.021875F;
            if (this.a.c(var17).q() && this.a.c(var17.a()) == ajz.af) {
                var3.b(var10, var11, var12);
                var3.a(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.d(), var6.e());
                var3.a(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var6.c(), var6.e());
                var3.a(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var6.c(), var6.f());
                var3.a(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.d(), var6.f());
                var3.b(1.0F, 1.0F, 1.0F);
                var3.a(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.d(), var8.e());
                var3.a(var25 + 0.015625, var26 + 0.0F, var27 + 1.0F, var8.c(), var8.e());
                var3.a(var25 + 0.015625, var26 + 0.0F, var27 + 0.0F, var8.c(), var8.f());
                var3.a(var25 + 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.d(), var8.f());
            }

            if (this.a.c(var18).q() && this.a.c(var18.a()) == ajz.af) {
                var3.b(var10, var11, var12);
                var3.a(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var6.c(), var6.f());
                var3.a(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var6.d(), var6.f());
                var3.a(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var6.d(), var6.e());
                var3.a(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var6.c(), var6.e());
                var3.b(1.0F, 1.0F, 1.0F);
                var3.a(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 1.0F, var8.c(), var8.f());
                var3.a(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 1.0F, var8.d(), var8.f());
                var3.a(var25 + 1.0F - 0.015625, var26 + 1.0F + 0.021875F, var27 + 0.0F, var8.d(), var8.e());
                var3.a(var25 + 1.0F - 0.015625, var26 + 0.0F, var27 + 0.0F, var8.c(), var8.e());
            }

            if (this.a.c(var19).q() && this.a.c(var19.a()) == ajz.af) {
                var3.b(var10, var11, var12);
                var3.a(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var6.c(), var6.f());
                var3.a(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.d(), var6.f());
                var3.a(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var6.d(), var6.e());
                var3.a(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var6.c(), var6.e());
                var3.b(1.0F, 1.0F, 1.0F);
                var3.a(var25 + 1.0F, var26 + 0.0F, var27 + 0.015625, var8.c(), var8.f());
                var3.a(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.d(), var8.f());
                var3.a(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 0.015625, var8.d(), var8.e());
                var3.a(var25 + 0.0F, var26 + 0.0F, var27 + 0.015625, var8.c(), var8.e());
            }

            if (this.a.c(var20).q() && this.a.c(var20.a()) == ajz.af) {
                var3.b(var10, var11, var12);
                var3.a(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.d(), var6.e());
                var3.a(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.c(), var6.e());
                var3.a(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var6.c(), var6.f());
                var3.a(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var6.d(), var6.f());
                var3.b(1.0F, 1.0F, 1.0F);
                var3.a(var25 + 1.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.d(), var8.e());
                var3.a(var25 + 1.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.c(), var8.e());
                var3.a(var25 + 0.0F, var26 + 0.0F, var27 + 1.0F - 0.015625, var8.c(), var8.f());
                var3.a(var25 + 0.0F, var26 + 1.0F + 0.021875F, var27 + 1.0F - 0.015625, var8.d(), var8.f());
            }
        }

        return true;
    }
}

