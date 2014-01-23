import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqi extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((akj)var1, var2);
    }

    private boolean a(akj var1, cw var2) {
        this.c(var1, var2);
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
        double var19 = var2.n();
        double var20 = var2.o();
        double var12 = var2.p();
        qu var14 = var1.c(de.c);
        float var15 = 0.125F;
        this.f(var1, var19 - 1.0 + var15, var20, var12, var14);
        this.e(var1, var19 + 1.0 - var15, var20, var12, var14);
        this.d(var1, var19, var20, var12 - 1.0 + var15, var14);
        this.c(var1, var19, var20, var12 + 1.0 - var15, var14);
        qu var16 = akj.e("inner");
        this.b(var1, var19, var20 - 1.0 + 0.25, var12, var16);
        this.a(var1, var19, var20 + 1.0 - 0.75, var12, var16);
        int var17 = this.a.g(var2);
        if (var17 > 0) {
            qu var18 = amo.e("water_still");
            this.b(var1, var19, var20 - 1.0 + akj.c(var17), var12, var18);
        }

        return true;
    }
}

