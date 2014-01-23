import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqv extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((alq)var1, var2);
    }

    public boolean a(alq var1, cw var2) {
        float var3 = 0.375F;
        float var4 = 0.625F;
        this.a(var3, 0.0, var3, var4, 1.0, var4);
        this.c(var1, var2);
        boolean var5 = false;
        boolean var6 = false;
        if (var1.e(this.a, var2.e()) || var1.e(this.a, var2.f())) {
            var5 = true;
        }

        if (var1.e(this.a, var2.c()) || var1.e(this.a, var2.d())) {
            var6 = true;
        }

        boolean var7 = var1.e(this.a, var2.e());
        boolean var8 = var1.e(this.a, var2.f());
        boolean var9 = var1.e(this.a, var2.c());
        boolean var10 = var1.e(this.a, var2.d());
        if (!var5 && !var6) {
            var5 = true;
        }

        var3 = 0.4375F;
        var4 = 0.5625F;
        float var11 = 0.75F;
        float var12 = 0.9375F;
        float var13 = var7 ? 0.0F : var3;
        float var14 = var8 ? 1.0F : var4;
        float var15 = var9 ? 0.0F : var3;
        float var16 = var10 ? 1.0F : var4;
        this.d = true;
        if (var5) {
            this.a(var13, var11, var3, var14, var12, var4);
            this.c(var1, var2);
        }

        if (var6) {
            this.a(var3, var11, var15, var4, var12, var16);
            this.c(var1, var2);
        }

        var11 = 0.375F;
        var12 = 0.5625F;
        if (var5) {
            this.a(var13, var11, var3, var14, var12, var4);
            this.c(var1, var2);
        }

        if (var6) {
            this.a(var3, var11, var15, var4, var12, var16);
            this.c(var1, var2);
        }

        this.d = false;
        var1.a(this.a, var2);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;

        for (int var5 = 0; var5 < 4; var5++) {
            float var6 = 0.125F;
            if (var5 == 0) {
                this.a(0.5F - var6, 0.0, 0.0, 0.5F + var6, 1.0, var6 * 2.0F);
            }

            if (var5 == 1) {
                this.a(0.5F - var6, 0.0, 1.0F - var6 * 2.0F, 0.5F + var6, 1.0, 1.0);
            }

            var6 = 0.0625F;
            if (var5 == 2) {
                this.a(0.5F - var6, 1.0F - var6 * 3.0F, -var6 * 2.0F, 0.5F + var6, 1.0F - var6, 1.0F + var6 * 2.0F);
            }

            if (var5 == 3) {
                this.a(0.5F - var6, 0.5F - var6 * 3.0F, -var6 * 2.0F, 0.5F + var6, 0.5F - var6, 1.0F + var6 * 2.0F);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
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
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c));
            var4.a();
            var4.b();
            var4.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d));
            var4.a();
            var4.b();
            var4.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e));
            var4.a();
            var4.b();
            var4.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f));
            var4.a();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }

        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

