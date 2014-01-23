import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqy extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((alu)var1, var2);
    }

    private boolean a(alu var1, cw var2) {
        this.c(var1, var2);
        bpw var3 = bpw.a;
        var3.b(var1.c(this.a, var2));
        int var4 = var1.d(this.a, var2);
        qu var5 = this.a(var1, de.a);
        float var6 = (var4 >> 16 & 0xFF) / 255.0F;
        float var7 = (var4 >> 8 & 0xFF) / 255.0F;
        float var8 = (var4 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var3.b(var6, var7, var8);
        double var29 = var2.n();
        double var30 = var2.o();
        double var13 = var2.p();
        float var15 = 0.1865F;
        this.f(var1, var29 - 0.5 + var15, var30, var13, var5);
        this.e(var1, var29 + 0.5 - var15, var30, var13, var5);
        this.d(var1, var29, var30, var13 - 0.5 + var15, var5);
        this.c(var1, var29, var30, var13 + 0.5 - var15, var5);
        this.b(var1, var29, var30 - 0.5 + var15 + 0.1875, var13, this.b(ajz.d));
        app var16 = this.a.r(var2);
        if (var16 != null && var16 instanceof aqe) {
            adm var17 = ((aqe)var16).a();
            int var18 = ((aqe)var16).b();
            if (var17 instanceof abs) {
                aju var19 = aju.a(var17);
                int var20 = var19.b();
                float var21 = 0.0F;
                float var22 = 4.0F;
                float var23 = 0.0F;
                var3.d(var21 / 16.0F, var22 / 16.0F, var23 / 16.0F);
                var4 = var19.d(this.a, var2);
                if (var4 != 16777215) {
                    var6 = (var4 >> 16 & 0xFF) / 255.0F;
                    var7 = (var4 >> 8 & 0xFF) / 255.0F;
                    var8 = (var4 & 0xFF) / 255.0F;
                    var3.b(var6, var7, var8);
                }

                if (var20 == 1) {
                    this.a(this.a(var19, de.a, var18), var29, var30, var13, 0.75F);
                } else if (var20 == 13) {
                    this.e = true;
                    float var24 = 0.125F;
                    this.a(0.5F - var24, 0.0, 0.5F - var24, 0.5F + var24, 0.25, 0.5F + var24);
                    this.c(var19, var2);
                    this.a(0.5F - var24, 0.25, 0.5F - var24, 0.5F + var24, 0.5, 0.5F + var24);
                    this.c(var19, var2);
                    this.a(0.5F - var24, 0.5, 0.5F - var24, 0.5F + var24, 0.75, 0.5F + var24);
                    this.c(var19, var2);
                    this.e = false;
                    this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                }

                var3.d(-var21 / 16.0F, -var22 / 16.0F, -var23 / 16.0F);
            }
        }

        return true;
    }
}

