import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brq extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aor)var1, var2);
    }

    private boolean a(aor var1, cw var2) {
        bpw var3 = bpw.a;
        var3.b(var1.c(this.a, var2));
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
        var1.a(this.a, var2);
        int var15 = var1.e(this.a, var2);
        double var16 = var2.n();
        double var11 = var2.o();
        double var13 = var2.p();
        if (var15 < 0) {
            this.a(var1, this.a.g(var2), this.k, var16, var11 - 0.0625, var13);
        } else {
            this.a(var1, this.a.g(var2), 0.5, var16, var11 - 0.0625, var13);
            this.a(var1, this.a.g(var2), var15, this.k, var16, var11 - 0.0625, var13);
        }

        return true;
    }

    private void a(aju var1, int var2, double var3, double var5, double var7, double var9) {
        bpw var11 = bpw.a;
        qu var12 = this.a(var1, de.a, var2);
        if (this.b()) {
            var12 = this.b;
        }

        double var13 = var12.c();
        double var15 = var12.e();
        double var17 = var12.d();
        double var19 = var12.b(var3 * 16.0);
        double var21 = var5 + 0.5 - 0.45F;
        double var23 = var5 + 0.5 + 0.45F;
        double var25 = var9 + 0.5 - 0.45F;
        double var27 = var9 + 0.5 + 0.45F;
        var11.a(var21, var7 + var3, var25, var13, var15);
        var11.a(var21, var7 + 0.0, var25, var13, var19);
        var11.a(var23, var7 + 0.0, var27, var17, var19);
        var11.a(var23, var7 + var3, var27, var17, var15);
        var11.a(var23, var7 + var3, var27, var17, var15);
        var11.a(var23, var7 + 0.0, var27, var17, var19);
        var11.a(var21, var7 + 0.0, var25, var13, var19);
        var11.a(var21, var7 + var3, var25, var13, var15);
        var11.a(var21, var7 + var3, var27, var13, var15);
        var11.a(var21, var7 + 0.0, var27, var13, var19);
        var11.a(var23, var7 + 0.0, var25, var17, var19);
        var11.a(var23, var7 + var3, var25, var17, var15);
        var11.a(var23, var7 + var3, var25, var17, var15);
        var11.a(var23, var7 + 0.0, var25, var17, var19);
        var11.a(var21, var7 + 0.0, var27, var13, var19);
        var11.a(var21, var7 + var3, var27, var13, var15);
    }

    private void a(aor var1, int var2, int var3, double var4, double var6, double var8, double var10) {
        bpw var12 = bpw.a;
        qu var13 = var1.h();
        if (this.b()) {
            var13 = this.b;
        }

        double var14 = var13.c();
        double var16 = var13.e();
        double var18 = var13.d();
        double var20 = var13.f();
        double var22 = var6 + 0.5 - 0.5;
        double var24 = var6 + 0.5 + 0.5;
        double var26 = var10 + 0.5 - 0.5;
        double var28 = var10 + 0.5 + 0.5;
        double var30 = var6 + 0.5;
        double var32 = var10 + 0.5;
        if ((var3 + 1) / 2 % 2 == 1) {
            double var34 = var18;
            var18 = var14;
            var14 = var34;
        }

        if (var3 < 2) {
            var12.a(var22, var8 + var4, var32, var14, var16);
            var12.a(var22, var8 + 0.0, var32, var14, var20);
            var12.a(var24, var8 + 0.0, var32, var18, var20);
            var12.a(var24, var8 + var4, var32, var18, var16);
            var12.a(var24, var8 + var4, var32, var18, var16);
            var12.a(var24, var8 + 0.0, var32, var18, var20);
            var12.a(var22, var8 + 0.0, var32, var14, var20);
            var12.a(var22, var8 + var4, var32, var14, var16);
        } else {
            var12.a(var30, var8 + var4, var28, var14, var16);
            var12.a(var30, var8 + 0.0, var28, var14, var20);
            var12.a(var30, var8 + 0.0, var26, var18, var20);
            var12.a(var30, var8 + var4, var26, var18, var16);
            var12.a(var30, var8 + var4, var26, var18, var16);
            var12.a(var30, var8 + 0.0, var26, var18, var20);
            var12.a(var30, var8 + 0.0, var28, var14, var20);
            var12.a(var30, var8 + var4, var28, var14, var16);
        }
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        var1.f();
        this.a(var1, var2, this.k, -0.5, -0.5, -0.5);
        var4.a();
    }
}

