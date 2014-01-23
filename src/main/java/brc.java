import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brc extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((amj)var1, var2);
    }

    public boolean a(amj var1, cw var2) {
        bpw var3 = bpw.a;
        qu var4 = this.a(var1, de.a);
        if (this.b()) {
            var4 = this.b;
        }

        var3.b(var1.c((ahw)this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        double var5 = var4.c();
        double var7 = var4.e();
        double var9 = var4.d();
        double var11 = var4.f();
        double var13 = var2.n();
        double var15 = var2.o();
        double var17 = var2.p();
        int var19 = this.a.g(var2);
        double var20 = 0.0;
        double var22 = 0.05F;
        if (var19 == 5) {
            var3.a(var13 + var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var5, var7);
            var3.a(var13 + var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var5, var11);
            var3.a(var13 + var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var9, var11);
            var3.a(var13 + var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var9, var7);
        }

        if (var19 == 4) {
            var3.a(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 1.0 + var20, var9, var11);
            var3.a(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 1.0 + var20, var9, var7);
            var3.a(var13 + 1.0 - var22, var15 + 1.0 + var20, var17 + 0.0 - var20, var5, var7);
            var3.a(var13 + 1.0 - var22, var15 + 0.0 - var20, var17 + 0.0 - var20, var5, var11);
        }

        if (var19 == 3) {
            var3.a(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + var22, var9, var11);
            var3.a(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + var22, var9, var7);
            var3.a(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + var22, var5, var7);
            var3.a(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + var22, var5, var11);
        }

        if (var19 == 2) {
            var3.a(var13 + 1.0 + var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var5, var7);
            var3.a(var13 + 1.0 + var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var5, var11);
            var3.a(var13 + 0.0 - var20, var15 + 0.0 - var20, var17 + 1.0 - var22, var9, var11);
            var3.a(var13 + 0.0 - var20, var15 + 1.0 + var20, var17 + 1.0 - var22, var9, var7);
        }

        return true;
    }
}

