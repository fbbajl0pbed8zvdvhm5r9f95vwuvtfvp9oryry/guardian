import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bri extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aqr)var1, var2, true);
    }

    private void a(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        qu var16 = aqp.e("piston_side");
        if (this.b()) {
            var16 = this.b;
        }

        bpw var17 = bpw.a;
        double var18 = var16.c();
        double var20 = var16.e();
        double var22 = var16.a(var14);
        double var24 = var16.b(4.0);
        var17.b(var13, var13, var13);
        var17.a(var1, var7, var9, var22, var20);
        var17.a(var1, var5, var9, var18, var20);
        var17.a(var3, var5, var11, var18, var24);
        var17.a(var3, var7, var11, var22, var24);
    }

    private void b(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        qu var16 = aqp.e("piston_side");
        if (this.b()) {
            var16 = this.b;
        }

        bpw var17 = bpw.a;
        double var18 = var16.c();
        double var20 = var16.e();
        double var22 = var16.a(var14);
        double var24 = var16.b(4.0);
        var17.b(var13, var13, var13);
        var17.a(var1, var5, var11, var22, var20);
        var17.a(var1, var5, var9, var18, var20);
        var17.a(var3, var7, var9, var18, var24);
        var17.a(var3, var7, var11, var22, var24);
    }

    private void c(double var1, double var3, double var5, double var7, double var9, double var11, float var13, double var14) {
        qu var16 = aqp.e("piston_side");
        if (this.b()) {
            var16 = this.b;
        }

        bpw var17 = bpw.a;
        double var18 = var16.c();
        double var20 = var16.e();
        double var22 = var16.a(var14);
        double var24 = var16.b(4.0);
        var17.b(var13, var13, var13);
        var17.a(var3, var5, var9, var22, var20);
        var17.a(var1, var5, var9, var18, var20);
        var17.a(var1, var7, var11, var18, var24);
        var17.a(var3, var7, var11, var22, var24);
    }

    public void a(aju var1, cw var2, boolean var3) {
        this.e = true;
        this.a((aqr)var1, var2, var3);
        this.e = false;
    }

    private boolean a(aqr var1, cw var2, boolean var3) {
        int var4 = this.a.g(var2);
        de var5 = aqr.b(var4);
        float var6 = 0.25F;
        float var7 = 0.375F;
        float var8 = 0.625F;
        float var9 = var3 ? 1.0F : 0.5F;
        double var10 = var3 ? 16.0 : 8.0;
        double var12 = var2.n();
        double var14 = var2.o();
        double var16 = var2.p();
        if (var5 != null) {
            switch (var5) {
                case a:
                    this.n = 3;
                    this.o = 3;
                    this.p = 3;
                    this.q = 3;
                    this.a(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
                    this.c(var1, var2);
                    this.a(var12 + 0.375, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.625, 0.8F, var10);
                    this.a(var12 + 0.625, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.375, 0.8F, var10);
                    this.a(var12 + 0.375, var12 + 0.375, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.375, var16 + 0.625, 0.6F, var10);
                    this.a(var12 + 0.625, var12 + 0.625, var14 + 0.25, var14 + 0.25 + var9, var16 + 0.625, var16 + 0.375, 0.6F, var10);
                    break;
                case b:
                    this.a(0.0, 0.75, 0.0, 1.0, 1.0, 1.0);
                    this.c(var1, var2);
                    this.a(var12 + 0.375, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.625, 0.8F, var10);
                    this.a(var12 + 0.625, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.375, 0.8F, var10);
                    this.a(var12 + 0.375, var12 + 0.375, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.375, var16 + 0.625, 0.6F, var10);
                    this.a(var12 + 0.625, var12 + 0.625, var14 - 0.25 + 1.0 - var9, var14 - 0.25 + 1.0, var16 + 0.625, var16 + 0.375, 0.6F, var10);
                    break;
                case c:
                    this.p = 1;
                    this.q = 2;
                    this.a(0.0, 0.0, 0.0, 1.0, 1.0, 0.25);
                    this.c(var1, var2);
                    this.b(var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.b(var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 0.6F, var10);
                    this.b(var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 + 0.25, var16 + 0.25 + var9, 0.5F, var10);
                    this.b(var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 + 0.25, var16 + 0.25 + var9, 1.0F, var10);
                    break;
                case d:
                    this.p = 2;
                    this.q = 1;
                    this.r = 3;
                    this.s = 3;
                    this.a(0.0, 0.0, 0.75, 1.0, 1.0, 1.0);
                    this.c(var1, var2);
                    this.b(var12 + 0.375, var12 + 0.375, var14 + 0.625, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10);
                    this.b(var12 + 0.625, var12 + 0.625, var14 + 0.375, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.6F, var10);
                    this.b(var12 + 0.375, var12 + 0.625, var14 + 0.375, var14 + 0.375, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 0.5F, var10);
                    this.b(var12 + 0.625, var12 + 0.375, var14 + 0.625, var14 + 0.625, var16 - 0.25 + 1.0 - var9, var16 - 0.25 + 1.0, 1.0F, var10);
                    break;
                case e:
                    this.n = 1;
                    this.o = 2;
                    this.r = 2;
                    this.s = 1;
                    this.a(0.0, 0.0, 0.0, 0.25, 1.0, 1.0);
                    this.c(var1, var2);
                    this.c(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10);
                    this.c(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10);
                    this.c(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10);
                    this.c(var12 + 0.25, var12 + 0.25 + var9, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10);
                    break;
                case f:
                    this.n = 2;
                    this.o = 1;
                    this.r = 1;
                    this.s = 2;
                    this.a(0.75, 0.0, 0.0, 1.0, 1.0, 1.0);
                    this.c(var1, var2);
                    this.c(var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.375, var16 + 0.625, var16 + 0.375, 0.5F, var10);
                    this.c(var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.625, var16 + 0.375, var16 + 0.625, 1.0F, var10);
                    this.c(var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.375, var14 + 0.625, var16 + 0.375, var16 + 0.375, 0.6F, var10);
                    this.c(var12 - 0.25 + 1.0 - var9, var12 - 0.25 + 1.0, var14 + 0.625, var14 + 0.375, var16 + 0.625, var16 + 0.625, 0.6F, var10);
            }
        }

        this.n = 0;
        this.o = 0;
        this.p = 0;
        this.q = 0;
        this.r = 0;
        this.s = 0;
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }
}

