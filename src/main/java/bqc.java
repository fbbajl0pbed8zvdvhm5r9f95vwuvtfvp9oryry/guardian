import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqc extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ajt)var1, var2);
    }

    private boolean a(ajt var1, cw var2) {
        bpw var3 = bpw.a;
        int var4 = this.a.g(var2);
        de var5 = alb.k(var4);
        boolean var6 = ajt.b(var4);
        float var7 = 0.5F;
        float var8 = 1.0F;
        float var9 = 0.8F;
        float var10 = 0.6F;
        float var11 = var8;
        float var12 = var8;
        float var13 = var8;
        float var14 = var7;
        float var15 = var9;
        float var16 = var10;
        float var17 = var7;
        float var18 = var9;
        float var19 = var10;
        float var20 = var7;
        float var21 = var9;
        float var22 = var10;
        int var23 = var1.c(this.a, var2);
        var3.b(var23);
        var3.b(var14, var17, var20);
        qu var24 = this.a(var1, this.a, var2, de.a);
        double var25 = var24.c();
        double var27 = var24.d();
        double var29 = var24.e();
        double var31 = var24.f();
        double var33 = var2.n() + this.h;
        double var35 = var2.n() + this.i;
        double var37 = var2.o() + this.j + 0.1875;
        double var39 = var2.p() + this.l;
        double var41 = var2.p() + this.m;
        var3.a(var33, var37, var41, var25, var31);
        var3.a(var33, var37, var39, var25, var29);
        var3.a(var35, var37, var39, var27, var29);
        var3.a(var35, var37, var41, var27, var31);
        var3.b(var1.c(this.a, var2.a()));
        var3.b(var11, var12, var13);
        var24 = this.a(var1, this.a, var2, de.b);
        var25 = var24.c();
        var27 = var24.d();
        var29 = var24.e();
        var31 = var24.f();
        var33 = var25;
        var35 = var27;
        var37 = var29;
        var39 = var29;
        var41 = var25;
        double var43 = var27;
        double var45 = var31;
        double var47 = var31;
        if (var5 == de.d) {
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        } else if (var5 == de.c) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
        } else if (var5 == de.f) {
            var33 = var27;
            var39 = var31;
            var43 = var25;
            var45 = var29;
            var35 = var25;
            var37 = var31;
            var41 = var27;
            var47 = var29;
        }

        double var49 = var2.n() + this.h;
        double var51 = var2.n() + this.i;
        double var53 = var2.o() + this.k;
        double var55 = var2.p() + this.l;
        double var57 = var2.p() + this.m;
        var3.a(var51, var53, var57, var41, var45);
        var3.a(var51, var53, var55, var33, var37);
        var3.a(var49, var53, var55, var35, var39);
        var3.a(var49, var53, var57, var43, var47);
        de var59 = var5;
        if (var6) {
            var59 = var5.c();
        }

        de var60 = de.e;
        switch (var5) {
            case c:
            default:
                break;
            case d:
                var60 = de.f;
                break;
            case f:
                var60 = de.c;
                break;
            case e:
                var60 = de.d;
        }

        if (var59 != de.c && (this.e || var1.a(this.a, var2.c(), de.c))) {
            var3.b(this.l > 0.0 ? var23 : var1.c(this.a, var2.c()));
            var3.b(var15, var18, var21);
            this.c = var60 == de.c;
            this.c(var1, var2, this.a(var1, this.a, var2, de.c));
        }

        if (var59 != de.d && (this.e || var1.a(this.a, var2.d(), de.d))) {
            var3.b(this.m < 1.0 ? var23 : var1.c(this.a, var2.d()));
            var3.b(var15, var18, var21);
            this.c = var60 == de.d;
            this.d(var1, var2, this.a(var1, this.a, var2, de.d));
        }

        if (var59 != de.e && (this.e || var1.a(this.a, var2.e(), de.e))) {
            var3.b(this.l > 0.0 ? var23 : var1.c(this.a, var2.e()));
            var3.b(var16, var19, var22);
            this.c = var60 == de.e;
            this.e(var1, var2, this.a(var1, this.a, var2, de.e));
        }

        if (var59 != de.f && (this.e || var1.a(this.a, var2.f(), de.f))) {
            var3.b(this.m < 1.0 ? var23 : var1.c(this.a, var2.f()));
            var3.b(var16, var19, var22);
            this.c = var60 == de.f;
            this.f(var1, var2, this.a(var1, this.a, var2, de.f));
        }

        this.c = false;
        return true;
    }
}

