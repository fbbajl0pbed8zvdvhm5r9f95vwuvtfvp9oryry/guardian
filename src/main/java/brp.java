import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class brp extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((aop)var1, var2);
    }

    public boolean a(aop var1, cw var2) {
        var1.e(this.a, var2);
        this.a(var1);
        this.c(var1, var2);
        this.d = true;
        boolean var3 = var1.f(this.a, var2);
        this.a(var1);
        this.c(var1, var2);
        if (var3 && var1.g(this.a, var2)) {
            this.a(var1);
            this.c(var1, var2);
        }

        this.d = false;
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;

        for (int var5 = 0; var5 < 2; var5++) {
            if (var5 == 0) {
                this.a(0.0, 0.0, 0.0, 1.0, 1.0, 0.5);
            }

            if (var5 == 1) {
                this.a(0.0, 0.0, 0.5, 1.0, 0.5, 1.0);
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
    }
}

