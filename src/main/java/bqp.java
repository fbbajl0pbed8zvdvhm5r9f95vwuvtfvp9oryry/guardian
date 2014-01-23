import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqp extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((akz)var1, var2);
    }

    protected boolean a(akz var1, cw var2) {
        this.a(var1, var2, de.b(this.a.g(var2) & 3));
        return true;
    }

    protected void a(akz var1, cw var2, de var3) {
        this.c(var1, var2);
        bpw var4 = bpw.a;
        var4.b(var1.c((ahw)this.a, var2));
        var4.b(1.0F, 1.0F, 1.0F);
        int var5 = this.a.g(var2);
        qu var6 = this.a(var1, de.b, var5);
        double var7 = var6.c();
        double var9 = var6.d();
        double var11 = var6.e();
        double var13 = var6.f();
        double var15 = var2.n();
        double var17 = var2.o();
        double var19 = var2.p();
        double var21 = 0.125;
        double var23 = var15 + 1.0;
        double var25 = var15 + 1.0;
        double var27 = var15 + 0.0;
        double var29 = var15 + 0.0;
        double var31 = var19 + 0.0;
        double var33 = var19 + 1.0;
        double var35 = var19 + 1.0;
        double var37 = var19 + 0.0;
        double var39 = var17 + var21;
        if (var3 == de.c) {
            var23 = var25 = var15 + 0.0;
            var27 = var29 = var15 + 1.0;
            var31 = var37 = var19 + 1.0;
            var33 = var35 = var19 + 0.0;
        } else if (var3 == de.f) {
            var23 = var29 = var15 + 0.0;
            var25 = var27 = var15 + 1.0;
            var31 = var33 = var19 + 0.0;
            var35 = var37 = var19 + 1.0;
        } else if (var3 == de.e) {
            var23 = var29 = var15 + 1.0;
            var25 = var27 = var15 + 0.0;
            var31 = var33 = var19 + 1.0;
            var35 = var37 = var19 + 0.0;
        }

        var4.a(var29, var39, var37, var7, var11);
        var4.a(var27, var39, var35, var7, var13);
        var4.a(var25, var39, var33, var9, var13);
        var4.a(var23, var39, var31, var9, var11);
    }
}

