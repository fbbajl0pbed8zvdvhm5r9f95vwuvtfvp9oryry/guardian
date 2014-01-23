import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqr extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((alf)var1, var2);
    }

    public boolean a(alf var1, cw var2) {
        bpw var3 = bpw.a;
        var3.b(var1.c((ahw)this.a, var2));
        int var4 = var1.d(this.a, var2);
        float var5 = (var4 >> 16 & 0xFF) / 255.0F;
        float var6 = (var4 >> 8 & 0xFF) / 255.0F;
        float var7 = (var4 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var8 = (var5 * 30.0F + var6 * 59.0F + var7 * 11.0F) / 100.0F;
            float var9 = (var5 * 30.0F + var6 * 70.0F) / 100.0F;
            float var10 = (var5 * 30.0F + var7 * 70.0F) / 100.0F;
            var5 = var8;
            var6 = var9;
            var7 = var10;
        }

        var3.b(var5, var6, var7);
        int var59 = var2.n();
        int var60 = var2.o();
        int var61 = var2.p();
        long var11 = var59 * 3129871 ^ var61 * 116129781L;
        var11 = var11 * var11 * 42317861L + var11 * 11L;
        double var13 = var59;
        double var15 = var60;
        double var17 = var61;
        var13 += ((float)(var11 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
        var17 += ((float)(var11 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        int var19 = this.a.g(var2);
        int var20 = 0;
        boolean var21 = alf.c(var19);
        if (var21) {
            if (this.a.c(var2.b()) != var1) {
                return false;
            }

            var20 = alf.d(this.a.g(var2.b()));
        } else {
            var20 = alf.d(var19);
        }

        qu var22 = var1.a(var21, var20);
        this.a(var22, var13, var15, var17, 1.0F);
        if (var21 && var20 == 0) {
            qu var23 = var1.b[0];
            double var24 = Math.cos(var11 * 0.8) * Math.PI * 0.1;
            double var26 = Math.cos(var24);
            double var28 = Math.sin(var24);
            double var30 = var23.c();
            double var32 = var23.e();
            double var34 = var23.d();
            double var36 = var23.f();
            double var38 = 0.3;
            double var40 = -0.05;
            double var42 = 0.5 + 0.3 * var26 - 0.5 * var28;
            double var44 = 0.5 + 0.5 * var26 + 0.3 * var28;
            double var46 = 0.5 + 0.3 * var26 + 0.5 * var28;
            double var48 = 0.5 + -0.5 * var26 + 0.3 * var28;
            double var50 = 0.5 + -0.05 * var26 + 0.5 * var28;
            double var52 = 0.5 + -0.5 * var26 + -0.05 * var28;
            double var54 = 0.5 + -0.05 * var26 - 0.5 * var28;
            double var56 = 0.5 + 0.5 * var26 + -0.05 * var28;
            var3.a(var13 + var50, var15 + 1.0, var17 + var52, var30, var36);
            var3.a(var13 + var54, var15 + 1.0, var17 + var56, var34, var36);
            var3.a(var13 + var42, var15 + 0.0, var17 + var44, var34, var32);
            var3.a(var13 + var46, var15 + 0.0, var17 + var48, var30, var32);
            qu var58 = var1.b[1];
            var30 = var58.c();
            var32 = var58.e();
            var34 = var58.d();
            var36 = var58.f();
            var3.a(var13 + var54, var15 + 1.0, var17 + var56, var30, var36);
            var3.a(var13 + var50, var15 + 1.0, var17 + var52, var34, var36);
            var3.a(var13 + var46, var15 + 0.0, var17 + var48, var34, var32);
            var3.a(var13 + var42, var15 + 0.0, var17 + var44, var30, var32);
        }

        return true;
    }
}

