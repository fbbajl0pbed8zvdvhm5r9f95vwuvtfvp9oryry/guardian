import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bql extends bqp {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((akq)var1, var2);
    }

    private boolean a(akq var1, cw var2) {
        bpw var3 = bpw.a;
        var3.b(var1.c(this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        int var4 = this.a.g(var2);
        de var5 = de.b(var4 & 3);
        double var6 = 0.0;
        double var8 = -0.1875;
        double var10 = 0.0;
        double var12 = 0.0;
        double var14 = 0.0;
        qu var16;
        if (var1.d(var4)) {
            var16 = ajz.aA.c(de.a);
        } else {
            var8 -= 0.1875;
            var16 = ajz.az.c(de.a);
        }

        switch (var5) {
            case d:
                var10 = -0.3125;
                var14 = 1.0;
                break;
            case c:
                var10 = 0.3125;
                var14 = -1.0;
                break;
            case f:
                var6 = -0.3125;
                var12 = 1.0;
                break;
            case e:
                var6 = 0.3125;
                var12 = -1.0;
        }

        double var17 = var2.n();
        double var19 = var2.o();
        double var21 = var2.p();
        this.a(var1, var17 + 0.25 * var12 + 0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + 0.1875 * var12, 0.0, 0.0, var4);
        this.a(var1, var17 + 0.25 * var12 + -0.1875 * var14, var19 - 0.1875, var21 + 0.25 * var14 + -0.1875 * var12, 0.0, 0.0, var4);
        this.a(var16);
        this.a(var1, var17 + var6, var19 + var8, var21 + var10, 0.0, 0.0, var4);
        this.a();
        super.a(var1, var2, var5);
        return true;
    }
}

