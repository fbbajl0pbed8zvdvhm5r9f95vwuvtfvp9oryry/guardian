import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class brt extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aoz)var1, var2);
    }

    public boolean a(aoz var1, cw var2) {
        int var3 = this.a.g(var2);
        bpw var4 = bpw.a;
        var4.b(var1.c((ahw)this.a, var2));
        var4.b(1.0F, 1.0F, 1.0F);
        double var5 = var2.n();
        double var7 = var2.o();
        double var9 = var2.p();
        double var11 = 0.4F;
        double var13 = 0.5 - var11;
        double var15 = 0.2F;
        if (var3 == 1) {
            this.a(var1, var5 - var13, var7 + var15, var9, -var11, 0.0, 0);
        } else if (var3 == 2) {
            this.a(var1, var5 + var13, var7 + var15, var9, var11, 0.0, 0);
        } else if (var3 == 3) {
            this.a(var1, var5, var7 + var15, var9 - var13, 0.0, -var11, 0);
        } else if (var3 == 4) {
            this.a(var1, var5, var7 + var15, var9 + var13, 0.0, var11, 0);
        } else {
            this.a(var1, var5, var7, var9, 0.0, 0.0, 0);
        }

        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        this.a(var1, -0.5, -0.5, -0.5, 0.0, 0.0, 0);
        var4.a();
    }
}

