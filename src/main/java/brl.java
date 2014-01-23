import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brl extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ajq)var1, var2);
    }

    public boolean a(ajq var1, cw var2) {
        bpw var3 = bpw.a;
        int var4 = this.a.g(var2);
        qu var5 = this.a(var1, de.a, var4);
        if (this.b()) {
            var5 = this.b;
        }

        if (var1.h()) {
            var4 &= 7;
        }

        var3.b(var1.c((ahw)this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        double var6 = var5.c();
        double var8 = var5.e();
        double var10 = var5.d();
        double var12 = var5.f();
        double var14 = 0.0625;
        double var16 = var2.n();
        double var18 = var2.o();
        double var20 = var2.p();
        double var22 = var16 + 1.0;
        double var24 = var16 + 1.0;
        double var26 = var16 + 0.0;
        double var28 = var16 + 0.0;
        double var30 = var20 + 0.0;
        double var32 = var20 + 1.0;
        double var34 = var20 + 1.0;
        double var36 = var20 + 0.0;
        double var38 = var18 + var14;
        double var40 = var18 + var14;
        double var42 = var18 + var14;
        double var44 = var18 + var14;
        if (var4 == 1 || var4 == 2 || var4 == 3 || var4 == 7) {
            var22 = var28 = var16 + 1.0;
            var24 = var26 = var16 + 0.0;
            var30 = var32 = var20 + 1.0;
            var34 = var36 = var20 + 0.0;
        } else if (var4 == 8) {
            var22 = var24 = var16 + 0.0;
            var26 = var28 = var16 + 1.0;
            var30 = var36 = var20 + 1.0;
            var32 = var34 = var20 + 0.0;
        } else if (var4 == 9) {
            var22 = var28 = var16 + 0.0;
            var24 = var26 = var16 + 1.0;
            var30 = var32 = var20 + 0.0;
            var34 = var36 = var20 + 1.0;
        }

        if (var4 == 2 || var4 == 4) {
            var38++;
            var44++;
        } else if (var4 == 3 || var4 == 5) {
            var40++;
            var42++;
        }

        var3.a(var22, var38, var30, var10, var8);
        var3.a(var24, var40, var32, var10, var12);
        var3.a(var26, var42, var34, var6, var12);
        var3.a(var28, var44, var36, var6, var8);
        var3.a(var28, var44, var36, var6, var8);
        var3.a(var26, var42, var34, var6, var12);
        var3.a(var24, var40, var32, var10, var12);
        var3.a(var22, var38, var30, var10, var8);
        return true;
    }
}

