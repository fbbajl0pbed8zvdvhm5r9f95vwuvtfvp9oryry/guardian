import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brm extends bqp {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((any)var1, var2);
    }

    private boolean a(any var1, cw var2) {
        int var3 = this.a.g(var2);
        de var4 = de.b(var3 & 3);
        int var5 = (var3 & 12) >> 2;
        bpw var6 = bpw.a;
        var6.b(var1.c(this.a, var2));
        var6.b(1.0F, 1.0F, 1.0F);
        double var7 = -0.1875;
        boolean var9 = var1.b(this.a, var2, var3);
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        double var16 = 0.0;
        switch (var4) {
            case d:
                var16 = -0.3125;
                var12 = any.b[var5];
                break;
            case c:
                var16 = 0.3125;
                var12 = -any.b[var5];
                break;
            case f:
                var14 = -0.3125;
                var10 = any.b[var5];
                break;
            case e:
                var14 = 0.3125;
                var10 = -any.b[var5];
        }

        double var18 = var2.n();
        double var20 = var2.o();
        double var22 = var2.p();
        if (!var9) {
            this.a(var1, var18 + var10, var20 + var7, var22 + var12, 0.0, 0.0, 0);
        } else {
            qu var24 = this.b(ajz.h);
            this.a(var24);
            float var25 = 2.0F;
            float var26 = 14.0F;
            float var27 = 7.0F;
            float var28 = 9.0F;
            switch (var4) {
                case f:
                case e:
                    var25 = 7.0F;
                    var26 = 9.0F;
                    var27 = 2.0F;
                    var28 = 14.0F;
                case d:
                case c:
                default:
                    this.a(var25 / 16.0F + var10, 0.125, var27 / 16.0F + var12, var26 / 16.0F + var10, 0.25, var28 / 16.0F + var12);
                    double var29 = var24.a(var25);
                    double var31 = var24.b(var27);
                    double var33 = var24.a(var26);
                    double var35 = var24.b(var28);
                    var6.a(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var29, var31);
                    var6.a(var18 + var25 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var29, var35);
                    var6.a(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var28 / 16.0F + var12, var33, var35);
                    var6.a(var18 + var26 / 16.0F + var10, var20 + 0.25, var22 + var27 / 16.0F + var12, var33, var31);
                    this.c(var1, var2);
                    this.a(0.0, 0.0, 0.0, 1.0, 0.125, 1.0);
                    this.a();
            }
        }

        var6.b(var1.c(this.a, var2));
        var6.b(1.0F, 1.0F, 1.0F);
        this.a(var1, var18 + var14, var20 + var7, var22 + var16, 0.0, 0.0, 0);
        super.a(var1, var2);
        return true;
    }
}

