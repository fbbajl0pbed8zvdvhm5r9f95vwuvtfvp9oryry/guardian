import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqj extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((akm)var1, var2);
    }

    private boolean a(akm var1, cw var2) {
        bpw var3 = bpw.a;
        var3.b(var1.c(this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        int var4 = this.a.g(var2);
        de var5 = alb.k(var4);
        int var6 = akm.c(var4);
        qu var7 = var1.b(var6);
        int var8 = 4 + var6 * 2;
        int var9 = 5 + var6 * 2;
        double var10 = 15.0 - var8;
        double var12 = 15.0;
        double var14 = 4.0;
        double var16 = 4.0 + var9;
        double var18 = var7.a(var10);
        double var20 = var7.a(var12);
        double var22 = var7.b(var14);
        double var24 = var7.b(var16);
        double var26 = 0.0;
        double var28 = 0.0;
        switch (var5) {
            case c:
                var26 = 8.0 - var8 / 2;
                var28 = 1.0;
                break;
            case d:
                var26 = 8.0 - var8 / 2;
                var28 = 15.0 - var8;
                break;
            case f:
                var26 = 15.0 - var8;
                var28 = 8.0 - var8 / 2;
                break;
            case e:
                var26 = 1.0;
                var28 = 8.0 - var8 / 2;
        }

        double var30 = var2.n();
        double var32 = var2.o();
        double var34 = var2.p();
        double var36 = var30 + var26 / 16.0;
        double var38 = var30 + (var26 + var8) / 16.0;
        double var40 = var32 + (12.0 - var9) / 16.0;
        double var42 = var32 + 0.75;
        double var44 = var34 + var28 / 16.0;
        double var46 = var34 + (var28 + var8) / 16.0;
        var3.a(var36, var40, var44, var18, var24);
        var3.a(var36, var40, var46, var20, var24);
        var3.a(var36, var42, var46, var20, var22);
        var3.a(var36, var42, var44, var18, var22);
        var3.a(var38, var40, var46, var18, var24);
        var3.a(var38, var40, var44, var20, var24);
        var3.a(var38, var42, var44, var20, var22);
        var3.a(var38, var42, var46, var18, var22);
        var3.a(var38, var40, var44, var18, var24);
        var3.a(var36, var40, var44, var20, var24);
        var3.a(var36, var42, var44, var20, var22);
        var3.a(var38, var42, var44, var18, var22);
        var3.a(var36, var40, var46, var18, var24);
        var3.a(var38, var40, var46, var20, var24);
        var3.a(var38, var42, var46, var20, var22);
        var3.a(var36, var42, var46, var18, var22);
        int var48 = var8;
        if (var6 >= 2) {
            var48--;
        }

        var18 = var7.c();
        var20 = var7.a(var48);
        var22 = var7.e();
        var24 = var7.b(var48);
        var3.a(var36, var42, var46, var18, var24);
        var3.a(var38, var42, var46, var20, var24);
        var3.a(var38, var42, var44, var20, var22);
        var3.a(var36, var42, var44, var18, var22);
        var3.a(var36, var40, var44, var18, var22);
        var3.a(var38, var40, var44, var20, var22);
        var3.a(var38, var40, var46, var20, var24);
        var3.a(var36, var40, var46, var18, var24);
        var18 = var7.a(12.0);
        var20 = var7.d();
        var22 = var7.e();
        var24 = var7.b(4.0);
        var26 = 8.0;
        var28 = 0.0;
        switch (var5) {
            case c:
                var26 = 8.0;
                var28 = 0.0;
                break;
            case d:
                var26 = 8.0;
                var28 = 12.0;
                double var67 = var18;
                var18 = var20;
                var20 = var67;
                break;
            case f:
                var26 = 12.0;
                var28 = 8.0;
                double var49 = var18;
                var18 = var20;
                var20 = var49;
                break;
            case e:
                var26 = 0.0;
                var28 = 8.0;
        }

        var36 = var30 + var26 / 16.0;
        var38 = var30 + (var26 + 4.0) / 16.0;
        var40 = var32 + 0.75;
        var42 = var32 + 1.0;
        var44 = var34 + var28 / 16.0;
        var46 = var34 + (var28 + 4.0) / 16.0;
        if (var5 == de.c || var5 == de.d) {
            var3.a(var36, var40, var44, var20, var24);
            var3.a(var36, var40, var46, var18, var24);
            var3.a(var36, var42, var46, var18, var22);
            var3.a(var36, var42, var44, var20, var22);
            var3.a(var36, var40, var46, var18, var24);
            var3.a(var36, var40, var44, var20, var24);
            var3.a(var36, var42, var44, var20, var22);
            var3.a(var36, var42, var46, var18, var22);
        } else if (var5 == de.e || var5 == de.f) {
            var3.a(var38, var40, var44, var18, var24);
            var3.a(var36, var40, var44, var20, var24);
            var3.a(var36, var42, var44, var20, var22);
            var3.a(var38, var42, var44, var18, var22);
            var3.a(var36, var40, var44, var20, var24);
            var3.a(var38, var40, var44, var18, var24);
            var3.a(var38, var42, var44, var18, var22);
            var3.a(var36, var42, var44, var20, var22);
        }

        return true;
    }
}

