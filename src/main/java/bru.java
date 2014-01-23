import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bru extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((apc)var1, var2);
    }

    public boolean a(apc var1, cw var2) {
        bpw var3 = bpw.a;
        qu var4 = this.a(var1, de.a);
        int var5 = this.a.g(var2);
        boolean var6 = (var5 & 4) == 4;
        boolean var7 = (var5 & 2) == 2;
        if (this.b()) {
            var4 = this.b;
        }

        var3.b(var1.c(this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        double var8 = var4.c();
        double var10 = var4.b(var6 ? 2.0 : 0.0);
        double var12 = var4.d();
        double var14 = var4.b(var6 ? 4.0 : 2.0);
        double var16 = (var7 ? 3.5F : 1.5F) / 16.0;
        boolean var18 = apc.a(this.a, var2, var5, de.e);
        boolean var19 = apc.a(this.a, var2, var5, de.f);
        boolean var20 = apc.a(this.a, var2, var5, de.c);
        boolean var21 = apc.a(this.a, var2, var5, de.d);
        float var22 = 0.03125F;
        float var23 = 0.5F - var22 / 2.0F;
        float var24 = var23 + var22;
        double var25 = var2.n();
        double var27 = var2.o();
        double var29 = var2.p();
        if (!var20 && !var19 && !var21 && !var18) {
            var20 = true;
            var21 = true;
        }

        if (var20) {
            var3.a(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.a(var25 + var24, var27 + var16, var29, var12, var14);
            var3.a(var25 + var23, var27 + var16, var29, var12, var10);
            var3.a(var25 + var23, var27 + var16, var29, var12, var10);
            var3.a(var25 + var24, var27 + var16, var29, var12, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.25, var8, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.25, var8, var10);
        }

        if (var20 || var21 && !var19 && !var18) {
            var3.a(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.a(var25 + var23, var27 + var16, var29 + 0.25, var12, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.25, var12, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.5, var8, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.5, var8, var10);
        }

        if (var21 || var20 && !var19 && !var18) {
            var3.a(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.a(var25 + var23, var27 + var16, var29 + 0.5, var12, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.5, var12, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.75, var8, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.75, var8, var10);
        }

        if (var21) {
            var3.a(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.a(var25 + var23, var27 + var16, var29 + 0.75, var12, var10);
            var3.a(var25 + var24, var27 + var16, var29 + 0.75, var12, var14);
            var3.a(var25 + var24, var27 + var16, var29 + 1.0, var8, var14);
            var3.a(var25 + var23, var27 + var16, var29 + 1.0, var8, var10);
        }

        if (var18) {
            var3.a(var25, var27 + var16, var29 + var24, var8, var14);
            var3.a(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.25, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.25, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var18 || var19 && !var20 && !var21) {
            var3.a(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
            var3.a(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.25, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.5, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.5, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.25, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19 || var18 && !var20 && !var21) {
            var3.a(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
            var3.a(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.5, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.75, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.75, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.5, var27 + var16, var29 + var24, var8, var14);
        }

        if (var19) {
            var3.a(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
            var3.a(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 0.75, var27 + var16, var29 + var23, var8, var10);
            var3.a(var25 + 1.0, var27 + var16, var29 + var23, var12, var10);
            var3.a(var25 + 1.0, var27 + var16, var29 + var24, var12, var14);
            var3.a(var25 + 0.75, var27 + var16, var29 + var24, var8, var14);
        }

        return true;
    }
}

