import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqs extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((alg)var1, var2);
    }

    public boolean a(alg var1, cw var2) {
        byte var3 = 0;

        for (int var4 = 0; var4 < 8; var4++) {
            byte var5 = 0;
            byte var6 = 1;
            if (var4 == 0) {
                var5 = 2;
            }

            if (var4 == 1) {
                var5 = 3;
            }

            if (var4 == 2) {
                var5 = 4;
            }

            if (var4 == 3) {
                var5 = 5;
                var6 = 2;
            }

            if (var4 == 4) {
                var5 = 6;
                var6 = 3;
            }

            if (var4 == 5) {
                var5 = 7;
                var6 = 5;
            }

            if (var4 == 6) {
                var5 = 6;
                var6 = 2;
            }

            if (var4 == 7) {
                var5 = 3;
            }

            float var7 = var5 / 16.0F;
            float var8 = 1.0F - var3 / 16.0F;
            float var9 = 1.0F - (var3 + var6) / 16.0F;
            var3 += var6;
            this.a(0.5F - var7, var9, 0.5F - var7, 0.5F + var7, var8, 0.5F + var7);
            this.c(var1, var2);
        }

        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;
        byte var5 = 0;
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        var4.b();

        for (int var6 = 0; var6 < 8; var6++) {
            byte var7 = 0;
            byte var8 = 1;
            if (var6 == 0) {
                var7 = 2;
            }

            if (var6 == 1) {
                var7 = 3;
            }

            if (var6 == 2) {
                var7 = 4;
            }

            if (var6 == 3) {
                var7 = 5;
                var8 = 2;
            }

            if (var6 == 4) {
                var7 = 6;
                var8 = 3;
            }

            if (var6 == 5) {
                var7 = 7;
                var8 = 5;
            }

            if (var6 == 6) {
                var7 = 6;
                var8 = 2;
            }

            if (var6 == 7) {
                var7 = 3;
            }

            float var9 = var7 / 16.0F;
            float var10 = 1.0F - var5 / 16.0F;
            float var11 = 1.0F - (var5 + var8) / 16.0F;
            var5 += var8;
            this.a(0.5F - var9, var11, 0.5F - var9, 0.5F + var9, var10, 0.5F + var9);
            var4.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a));
            var4.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b));
            var4.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c));
            var4.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d));
            var4.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e));
            var4.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f));
        }

        var4.a();
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

