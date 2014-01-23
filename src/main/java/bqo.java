import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqo extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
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
        int var19 = var2.n();
        int var20 = var2.o();
        int var21 = var2.p();
        double var11 = var19;
        double var13 = var20;
        double var15 = var21;
        if (var1 == ajz.H) {
            long var17 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var17 = var17 * var17 * 42317861L + var17 * 11L;
            var11 += ((float)(var17 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
            var13 += ((float)(var17 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
            var15 += ((float)(var17 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
        } else if (var1 == ajz.O || var1 == ajz.N) {
            long var23 = var19 * 3129871 ^ var21 * 116129781L ^ var20;
            var23 = var23 * var23 * 42317861L + var23 * 11L;
            var11 += ((float)(var23 >> 16 & 15L) / 15.0F - 0.5) * 0.3;
            var15 += ((float)(var23 >> 24 & 15L) / 15.0F - 0.5) * 0.3;
        }

        qu var25 = this.a(var1, de.a, this.a.g(var2));
        this.a(var25, var11, var13, var15, 1.0F);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        qu var5 = this.a(var1, de.a, var2);
        this.a(var5, -0.5, -0.5, -0.5, 1.0F);
        var4.a();
    }
}

