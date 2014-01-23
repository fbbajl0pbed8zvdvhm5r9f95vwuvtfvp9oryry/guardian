import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brw extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ape)var1, var2);
    }

    public boolean a(ape var1, cw var2) {
        bpw var3 = bpw.a;
        qu var4 = this.a(var1, de.a);
        if (this.b()) {
            var4 = this.b;
        }

        var3.b(var1.c((ahw)this.a, var2));
        int var5 = var1.d(this.a, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        var3.b(var6, var7, var8);
        double var22 = var2.n();
        double var23 = var2.o();
        double var9 = var2.p();
        double var11 = var4.c();
        double var13 = var4.e();
        double var15 = var4.d();
        double var17 = var4.f();
        double var19 = 0.05F;
        int var21 = this.a.g(var2);
        if ((var21 & ape.N) != 0) {
            var3.a(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
            var3.a(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.a(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.a(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.a(var22 + var19, var23 + 1.0, var9 + 0.0, var15, var13);
            var3.a(var22 + var19, var23 + 0.0, var9 + 0.0, var15, var17);
            var3.a(var22 + var19, var23 + 0.0, var9 + 1.0, var11, var17);
            var3.a(var22 + var19, var23 + 1.0, var9 + 1.0, var11, var13);
        }

        if ((var21 & ape.M) != 0) {
            var3.a(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
            var3.a(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.a(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.a(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.a(var22 + 1.0 - var19, var23 + 0.0, var9 + 0.0, var11, var17);
            var3.a(var22 + 1.0 - var19, var23 + 1.0, var9 + 0.0, var11, var13);
            var3.a(var22 + 1.0 - var19, var23 + 1.0, var9 + 1.0, var15, var13);
            var3.a(var22 + 1.0 - var19, var23 + 0.0, var9 + 1.0, var15, var17);
        }

        if ((var21 & ape.b) != 0) {
            var3.a(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
            var3.a(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.a(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.a(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.a(var22 + 0.0, var23 + 0.0, var9 + var19, var11, var17);
            var3.a(var22 + 0.0, var23 + 1.0, var9 + var19, var11, var13);
            var3.a(var22 + 1.0, var23 + 1.0, var9 + var19, var15, var13);
            var3.a(var22 + 1.0, var23 + 0.0, var9 + var19, var15, var17);
        }

        if ((var21 & ape.a) != 0) {
            var3.a(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
            var3.a(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.a(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.a(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.a(var22 + 0.0, var23 + 1.0, var9 + 1.0 - var19, var15, var13);
            var3.a(var22 + 0.0, var23 + 0.0, var9 + 1.0 - var19, var15, var17);
            var3.a(var22 + 1.0, var23 + 0.0, var9 + 1.0 - var19, var11, var17);
            var3.a(var22 + 1.0, var23 + 1.0, var9 + 1.0 - var19, var11, var13);
        }

        if (this.a.c(var2.a()).q()) {
            var3.a(var22 + 1.0, var23 + 1.0 - var19, var9 + 0.0, var11, var13);
            var3.a(var22 + 1.0, var23 + 1.0 - var19, var9 + 1.0, var11, var17);
            var3.a(var22 + 0.0, var23 + 1.0 - var19, var9 + 1.0, var15, var17);
            var3.a(var22 + 0.0, var23 + 1.0 - var19, var9 + 0.0, var15, var13);
        }

        return true;
    }
}

