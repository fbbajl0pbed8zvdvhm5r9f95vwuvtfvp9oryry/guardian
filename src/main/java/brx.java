import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class brx extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((apg)var1, var2);
    }

    public boolean a(apg var1, cw var2) {
        boolean var3 = var1.e(this.a, var2.e());
        boolean var4 = var1.e(this.a, var2.f());
        boolean var5 = var1.e(this.a, var2.c());
        boolean var6 = var1.e(this.a, var2.d());
        boolean var7 = var5 && var6 && !var3 && !var4;
        boolean var8 = !var5 && !var6 && var3 && var4;
        boolean var9 = this.a.d(var2.a());
        if ((var7 || var8) && var9) {
            if (var7) {
                this.a(0.3125, 0.0, 0.0, 0.6875, 0.8125, 1.0);
                this.c(var1, var2);
            } else {
                this.a(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.c(var1, var2);
            }
        } else {
            this.a(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            this.c(var1, var2);
            if (var3) {
                this.a(0.0, 0.0, 0.3125, 0.25, 0.8125, 0.6875);
                this.c(var1, var2);
            }

            if (var4) {
                this.a(0.75, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
                this.c(var1, var2);
            }

            if (var5) {
                this.a(0.3125, 0.0, 0.0, 0.6875, 0.8125, 0.25);
                this.c(var1, var2);
            }

            if (var6) {
                this.a(0.3125, 0.0, 0.75, 0.6875, 0.8125, 1.0);
                this.c(var1, var2);
            }
        }

        var1.a(this.a, var2);
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;

        for (int var5 = 0; var5 < 2; var5++) {
            if (var5 == 0) {
                this.a(0.0, 0.0, 0.3125, 1.0, 0.8125, 0.6875);
            }

            if (var5 == 1) {
                this.a(0.25, 0.0, 0.25, 0.75, 1.0, 0.75);
            }

            GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
            var4.b();
            var4.c(0.0F, -1.0F, 0.0F);
            this.a(var1, 0.0, 0.0, 0.0, this.a(var1, de.a, var2));
            var4.a();
            var4.b();
            var4.c(0.0F, 1.0F, 0.0F);
            this.b(var1, 0.0, 0.0, 0.0, this.a(var1, de.b, var2));
            var4.a();
            var4.b();
            var4.c(0.0F, 0.0F, -1.0F);
            this.c(var1, 0.0, 0.0, 0.0, this.a(var1, de.c, var2));
            var4.a();
            var4.b();
            var4.c(0.0F, 0.0F, 1.0F);
            this.d(var1, 0.0, 0.0, 0.0, this.a(var1, de.d, var2));
            var4.a();
            var4.b();
            var4.c(-1.0F, 0.0F, 0.0F);
            this.e(var1, 0.0, 0.0, 0.0, this.a(var1, de.e, var2));
            var4.a();
            var4.b();
            var4.c(1.0F, 0.0F, 0.0F);
            this.f(var1, 0.0, 0.0, 0.0, this.a(var1, de.f, var2));
            var4.a();
            GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        }

        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    }
}

