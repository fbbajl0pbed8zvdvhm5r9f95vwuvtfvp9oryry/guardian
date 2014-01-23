import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bqq extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        bpw var3 = bpw.a;
        int var4 = this.a.g(var2);
        if ((var4 & 8) != 0) {
            if (this.a.c(var2.b()) != var1) {
                return false;
            }
        } else if (this.a.c(var2.a()) != var1) {
            return false;
        }

        float var5 = 0.5F;
        float var6 = 1.0F;
        float var7 = 0.8F;
        float var8 = 0.6F;
        int var9 = var1.c(this.a, var2);
        var3.b(this.j > 0.0 ? var9 : var1.c(this.a, var2.b()));
        var3.b(var5, var5, var5);
        this.a(var1, var2, this.a(var1, this.a, var2, de.a));
        var3.b(this.k < 1.0 ? var9 : var1.c(this.a, var2.a()));
        var3.b(var6, var6, var6);
        this.b(var1, var2, this.a(var1, this.a, var2, de.b));
        var3.b(this.l > 0.0 ? var9 : var1.c(this.a, var2.c()));
        var3.b(var7, var7, var7);
        qu var10 = this.a(var1, this.a, var2, de.c);
        this.c(var1, var2, var10);
        this.c = false;
        var3.b(this.m < 1.0 ? var9 : var1.c(this.a, var2.d()));
        var3.b(var7, var7, var7);
        var10 = this.a(var1, this.a, var2, de.d);
        this.d(var1, var2, var10);
        this.c = false;
        var3.b(this.h > 0.0 ? var9 : var1.c(this.a, var2.e()));
        var3.b(var8, var8, var8);
        var10 = this.a(var1, this.a, var2, de.e);
        this.e(var1, var2, var10);
        this.c = false;
        var3.b(this.i < 1.0 ? var9 : var1.c(this.a, var2.f()));
        var3.b(var8, var8, var8);
        var10 = this.a(var1, this.a, var2, de.f);
        this.f(var1, var2, var10);
        this.c = false;
        return true;
    }
}

