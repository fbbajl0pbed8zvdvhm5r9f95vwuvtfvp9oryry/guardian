import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqn extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        bpw var3 = bpw.a;
        var3.b(var1.c(this.a, var2));
        var3.b(1.0F, 1.0F, 1.0F);
        double var4 = var2.n();
        double var6 = var2.o();
        double var8 = var2.p();
        this.a(var1, this.a.g(var2), var4, var6 - 0.0625, var8);
        return true;
    }

    private void a(aju var1, int var2, double var3, double var5, double var7) {
        bpw var9 = bpw.a;
        qu var10 = this.a(var1, de.a, var2);
        if (this.b()) {
            var10 = this.b;
        }

        double var11 = var10.c();
        double var13 = var10.e();
        double var15 = var10.d();
        double var17 = var10.f();
        double var19 = var3 + 0.5 - 0.25;
        double var21 = var3 + 0.5 + 0.25;
        double var23 = var7 + 0.5 - 0.5;
        double var25 = var7 + 0.5 + 0.5;
        var9.a(var19, var5 + 1.0, var23, var11, var13);
        var9.a(var19, var5 + 0.0, var23, var11, var17);
        var9.a(var19, var5 + 0.0, var25, var15, var17);
        var9.a(var19, var5 + 1.0, var25, var15, var13);
        var9.a(var19, var5 + 1.0, var25, var11, var13);
        var9.a(var19, var5 + 0.0, var25, var11, var17);
        var9.a(var19, var5 + 0.0, var23, var15, var17);
        var9.a(var19, var5 + 1.0, var23, var15, var13);
        var9.a(var21, var5 + 1.0, var25, var11, var13);
        var9.a(var21, var5 + 0.0, var25, var11, var17);
        var9.a(var21, var5 + 0.0, var23, var15, var17);
        var9.a(var21, var5 + 1.0, var23, var15, var13);
        var9.a(var21, var5 + 1.0, var23, var11, var13);
        var9.a(var21, var5 + 0.0, var23, var11, var17);
        var9.a(var21, var5 + 0.0, var25, var15, var17);
        var9.a(var21, var5 + 1.0, var25, var15, var13);
        var19 = var3 + 0.5 - 0.5;
        var21 = var3 + 0.5 + 0.5;
        var23 = var7 + 0.5 - 0.25;
        var25 = var7 + 0.5 + 0.25;
        var9.a(var19, var5 + 1.0, var23, var11, var13);
        var9.a(var19, var5 + 0.0, var23, var11, var17);
        var9.a(var21, var5 + 0.0, var23, var15, var17);
        var9.a(var21, var5 + 1.0, var23, var15, var13);
        var9.a(var21, var5 + 1.0, var23, var11, var13);
        var9.a(var21, var5 + 0.0, var23, var11, var17);
        var9.a(var19, var5 + 0.0, var23, var15, var17);
        var9.a(var19, var5 + 1.0, var23, var15, var13);
        var9.a(var21, var5 + 1.0, var25, var11, var13);
        var9.a(var21, var5 + 0.0, var25, var11, var17);
        var9.a(var19, var5 + 0.0, var25, var15, var17);
        var9.a(var19, var5 + 1.0, var25, var15, var13);
        var9.a(var19, var5 + 1.0, var25, var11, var13);
        var9.a(var19, var5 + 0.0, var25, var11, var17);
        var9.a(var21, var5 + 0.0, var25, var15, var17);
        var9.a(var21, var5 + 1.0, var25, var15, var13);
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        this.a(var1, var2, -0.5, -0.5, -0.5);
        var4.a();
    }
}

