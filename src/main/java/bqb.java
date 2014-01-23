import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bqb extends bqf {
    @Override
    public boolean a(aju var1, cw var2) {
        var1.a(this.a, var2);
        this.a(var1);
        return this.a((ajs)var1, var2);
    }

    private boolean a(ajs var1, cw var2) {
        float var3 = 0.1875F;
        this.a(this.b(ajz.w));
        this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
        this.c(var1, var2);
        this.e = true;
        this.a(this.b(ajz.Z));
        this.a(0.125, 0.00625F, 0.125, 0.875, var3, 0.875);
        this.c(var1, var2);
        this.a(this.b(ajz.bJ));
        this.a(0.1875, var3, 0.1875, 0.8125, 0.875, 0.8125);
        this.c(var1, var2);
        this.e = false;
        this.a();
        return true;
    }

    @Override
    public void a(aju var1, int var2, float var3) {
        this.b(var1, var2, var3);
        this.a(var1);
        bpw var4 = bpw.a;

        for (int var5 = 0; var5 < 3; var5++) {
            if (var5 == 0) {
                this.a(0.125, 0.0, 0.125, 0.875, 0.1875, 0.875);
                this.a(this.b(ajz.Z));
            } else if (var5 == 1) {
                this.a(0.1875, 0.1875, 0.1875, 0.8125, 0.875, 0.8125);
                this.a(this.b(ajz.bJ));
            } else if (var5 == 2) {
                this.a(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
                this.a(this.b(ajz.w));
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
        this.a();
    }
}

