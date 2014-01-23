import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bpz extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ajm)var1, var2, this.a.g(var2));
    }

    public boolean a(ajm var1, cw var2, int var3) {
        bpw var4 = bpw.a;
        var4.b(var1.c((ahw)this.a, var2));
        int var5 = var1.d(this.a, var2);
        float var6 = (var5 >> 16 & 0xFF) / 255.0F;
        float var7 = (var5 >> 8 & 0xFF) / 255.0F;
        float var8 = (var5 & 0xFF) / 255.0F;
        if (bpi.a) {
            float var9 = (var6 * 30.0F + var7 * 59.0F + var8 * 11.0F) / 100.0F;
            float var10 = (var6 * 30.0F + var7 * 70.0F) / 100.0F;
            float var11 = (var6 * 30.0F + var8 * 70.0F) / 100.0F;
            var6 = var9;
            var7 = var10;
            var8 = var11;
        }

        var4.b(var6, var7, var8);
        return this.a(var1, var2, var3, false);
    }

    private boolean a(ajm var1, cw var2, int var3, boolean var4) {
        int var5 = var4 ? 0 : var3 & 3;
        de var6 = de.b(var5);
        boolean var7 = false;
        float var8 = 0.0F;
        switch (var6) {
            case c:
                this.p = 1;
                this.q = 2;
                break;
            case d:
                this.p = 2;
                this.q = 1;
                this.r = 3;
                this.s = 3;
                break;
            case e:
                this.n = 1;
                this.o = 2;
                this.r = 2;
                this.s = 1;
                var7 = true;
                break;
            case f:
                this.n = 2;
                this.o = 1;
                this.r = 1;
                this.s = 2;
                var7 = true;
        }

        var8 = this.a(var1, var2, 0, var8, 0.75F, 0.25F, 0.75F, var7, var4, var3);
        var8 = this.a(var1, var2, 1, var8, 0.5F, 0.0625F, 0.625F, var7, var4, var3);
        var8 = this.a(var1, var2, 2, var8, 0.25F, 0.3125F, 0.5F, var7, var4, var3);
        var8 = this.a(var1, var2, 3, var8, 0.625F, 0.375F, 1.0F, var7, var4, var3);
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.n = 0;
        this.o = 0;
        this.p = 0;
        this.q = 0;
        this.r = 0;
        this.s = 0;
        return true;
    }

    private float a(ajm var1, cw var2, int var3, float var4, float var5, float var6, float var7, boolean var8, boolean var9, int var10) {
        if (var8) {
            float var11 = var5;
            var5 = var7;
            var7 = var11;
        }

        var5 /= 2.0F;
        var7 /= 2.0F;
        var1.b = var3;
        this.a(0.5F - var5, var4, 0.5F - var7, 0.5F + var5, var4 + var6, 0.5F + var7);
        if (var9) {
            bpw var14 = bpw.a;
            var14.b();
            var14.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a, var10));
            var14.a();
            var14.b();
            var14.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b, var10));
            var14.a();
            var14.b();
            var14.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c, var10));
            var14.a();
            var14.b();
            var14.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d, var10));
            var14.a();
            var14.b();
            var14.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e, var10));
            var14.a();
            var14.b();
            var14.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f, var10));
            var14.a();
        } else {
            this.c(var1, var2);
        }

        return var4 + var6;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
        this.a((ajm)var1, cw.a, var2 << 2, true);
        GL11.glTranslatef(0.5F, 0.5F, 0.5F);
    }
}

