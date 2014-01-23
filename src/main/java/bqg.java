import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqg extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((akc)var1, var2);
    }

    private boolean a(akc var1, cw var2) {
        this.a(0.4375, 0.0, 0.4375, 0.5625, 0.875, 0.5625);
        this.c(var1, var2);
        this.a(var1.h());
        this.e = true;
        this.a(0.5625, 0.0, 0.3125, 0.9375, 0.125, 0.6875);
        this.c(var1, var2);
        this.a(0.125, 0.0, 0.0625, 0.5, 0.125, 0.4375);
        this.c(var1, var2);
        this.a(0.125, 0.0, 0.5625, 0.5, 0.125, 0.9375);
        this.c(var1, var2);
        this.e = false;
        this.a();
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
        qu var35 = this.a(var1, de.a, 0);
        if (this.b()) {
            var35 = this.b;
        }

        double var36 = var35.e();
        double var11 = var35.f();
        int var13 = this.a.g(var2);

        for (int var14 = 0; var14 < 3; var14++) {
            double var15 = var14 * Math.PI * 2.0 / 3.0 + (Math.PI / 2);
            double var17 = var35.a(8.0);
            double var19 = var35.d();
            if ((var13 & 1 << var14) != 0) {
                var19 = var35.c();
            }

            double var21 = var2.n();
            double var23 = var2.o();
            double var25 = var2.p();
            double var27 = var21 + 0.5;
            double var29 = var21 + 0.5 + Math.sin(var15) * 8.0 / 16.0;
            double var31 = var25 + 0.5;
            double var33 = var25 + 0.5 + Math.cos(var15) * 8.0 / 16.0;
            var3.a(var27, var23 + 1.0, var31, var17, var36);
            var3.a(var27, var23 + 0.0, var31, var17, var11);
            var3.a(var29, var23 + 0.0, var33, var19, var11);
            var3.a(var29, var23 + 1.0, var33, var19, var36);
            var3.a(var29, var23 + 1.0, var33, var19, var36);
            var3.a(var29, var23 + 0.0, var33, var19, var11);
            var3.a(var27, var23 + 0.0, var31, var17, var11);
            var3.a(var27, var23 + 1.0, var31, var17, var36);
        }

        var1.f();
        return true;
    }
}

