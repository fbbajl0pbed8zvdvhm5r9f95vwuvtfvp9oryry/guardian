import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqh extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        int var3 = var1.d(this.a, var2);
        float var4 = (var3 >> 16 & 0xFF) / 255.0F;
        float var5 = (var3 >> 8 & 0xFF) / 255.0F;
        float var6 = (var3 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var7 = (var4 * 30.0F + var5 * 59.0F + var6 * 11.0F) / 100.0F;
            float var8 = (var4 * 30.0F + var5 * 70.0F) / 100.0F;
            float var9 = (var4 * 30.0F + var6 * 70.0F) / 100.0F;
            var4 = var7;
            var5 = var8;
            var6 = var9;
        }

        return this.d(var1, var2, var4, var5, var6);
    }

    public boolean d(aju var1, cw var2, float var3, float var4, float var5) {
        bpw var6 = bpw.a;
        boolean var7 = false;
        float var8 = 0.5F;
        float var9 = 1.0F;
        float var10 = 0.8F;
        float var11 = 0.6F;
        float var12 = var8 * var3;
        float var13 = var9 * var3;
        float var14 = var10 * var3;
        float var15 = var11 * var3;
        float var16 = var8 * var4;
        float var17 = var9 * var4;
        float var18 = var10 * var4;
        float var19 = var11 * var4;
        float var20 = var8 * var5;
        float var21 = var9 * var5;
        float var22 = var10 * var5;
        float var23 = var11 * var5;
        float var24 = 0.0625F;
        int var25 = var1.c(this.a, var2);
        if (this.e || var1.a(this.a, var2.b(), de.a)) {
            var6.b(this.j > 0.0 ? var25 : var1.c(this.a, var2.b()));
            var6.b(var12, var16, var20);
            this.a(var1, var2, this.a(var1, this.a, var2, de.a));
        }

        if (this.e || var1.a(this.a, var2.a(), de.b)) {
            var6.b(this.k < 1.0 ? var25 : var1.c(this.a, var2.a()));
            var6.b(var13, var17, var21);
            this.b(var1, var2, this.a(var1, this.a, var2, de.b));
        }

        var6.b(var25);
        var6.b(var14, var18, var22);
        var6.d(0.0F, 0.0F, var24);
        this.c(var1, var2, this.a(var1, this.a, var2, de.c));
        var6.d(0.0F, 0.0F, -var24);
        var6.d(0.0F, 0.0F, -var24);
        this.d(var1, var2, this.a(var1, this.a, var2, de.d));
        var6.d(0.0F, 0.0F, var24);
        var6.b(var15, var19, var23);
        var6.d(var24, 0.0F, 0.0F);
        this.e(var1, var2, this.a(var1, this.a, var2, de.e));
        var6.d(-var24, 0.0F, 0.0F);
        var6.d(-var24, 0.0F, 0.0F);
        this.f(var1, var2, this.a(var1, this.a, var2, de.f));
        var6.d(var24, 0.0F, 0.0F);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        var1.f();
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        float var5 = 0.0625F;
        var4.b();
        var4.c(0.0F, -1.0F, 0.0F);
        this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a));
        var4.a();
        var4.b();
        var4.c(0.0F, 1.0F, 0.0F);
        this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b));
        var4.a();
        var4.b();
        var4.c(0.0F, 0.0F, -1.0F);
        var4.d(0.0F, 0.0F, var5);
        this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c));
        var4.d(0.0F, 0.0F, -var5);
        var4.a();
        var4.b();
        var4.c(0.0F, 0.0F, 1.0F);
        var4.d(0.0F, 0.0F, -var5);
        this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d));
        var4.d(0.0F, 0.0F, var5);
        var4.a();
        var4.b();
        var4.c(-1.0F, 0.0F, 0.0F);
        var4.d(var5, 0.0F, 0.0F);
        this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e));
        var4.d(-var5, 0.0F, 0.0F);
        var4.a();
        var4.b();
        var4.c(1.0F, 0.0F, 0.0F);
        var4.d(-var5, 0.0F, 0.0F);
        this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f));
        var4.d(var5, 0.0F, 0.0F);
        var4.a();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

