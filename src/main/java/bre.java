import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bre extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aph)var1, var2);
    }

    public boolean a(aph var1, cw var2) {
        bpw var3 = bpw.a;
        qu var4 = this.a(var1, de.b);
        if (this.b()) {
            var4 = this.b;
        }

        float var5 = 0.015625F;
        double var6 = var4.c();
        double var8 = var4.e();
        double var10 = var4.d();
        double var12 = var4.f();
        int var14 = var2.n();
        int var15 = var2.o();
        int var16 = var2.p();
        long var17 = var14 * 3129871 ^ var16 * 116129781L ^ var15;
        var17 = var17 * var17 * 42317861L + var17 * 11L;
        int var19 = (int)(var17 >> 16 & 3L);
        var3.b(var1.c((ahw)this.a, var2));
        float var20 = var14 + 0.5F;
        float var21 = var16 + 0.5F;
        float var22 = (var19 & 1) * 0.5F * (1 - var19 / 2 % 2 * 2);
        float var23 = (var19 + 1 & 1) * 0.5F * (1 - (var19 + 1) / 2 % 2 * 2);
        var3.c(var1.D());
        var3.a(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
        var3.a(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.a(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.a(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.c((var1.D() & 16711422) >> 1);
        var3.a(var20 - var22 - var23, var15 + var5, var21 + var22 - var23, var6, var12);
        var3.a(var20 - var22 + var23, var15 + var5, var21 - var22 - var23, var10, var12);
        var3.a(var20 + var22 + var23, var15 + var5, var21 - var22 + var23, var10, var8);
        var3.a(var20 + var22 - var23, var15 + var5, var21 + var22 + var23, var6, var8);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        var1.f();
        var4.a();
    }
}

