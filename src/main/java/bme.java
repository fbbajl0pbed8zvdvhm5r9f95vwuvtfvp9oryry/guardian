import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bme extends bli {
    private bmo[] a;
    private bmo[] b;

    public bme() {
        this.r = 64;
        this.s = 64;
        this.a = new bmo[3];
        this.a[0] = new bmo(this, 0, 16);
        this.a[0].a(-10.0F, 3.9F, -0.5F, 20, 3, 3);
        this.a[1] = new bmo(this).b(this.r, this.s);
        this.a[1].a(-2.0F, 6.9F, -0.5F);
        this.a[1].a(0, 22).a(0.0F, 0.0F, 0.0F, 3, 10, 3);
        this.a[1].a(24, 22).a(-4.0F, 1.5F, 0.5F, 11, 2, 2);
        this.a[1].a(24, 22).a(-4.0F, 4.0F, 0.5F, 11, 2, 2);
        this.a[1].a(24, 22).a(-4.0F, 6.5F, 0.5F, 11, 2, 2);
        this.a[2] = new bmo(this, 12, 22);
        this.a[2].a(0.0F, 0.0F, 0.0F, 3, 6, 3);
        this.b = new bmo[3];
        this.b[0] = new bmo(this, 0, 0);
        this.b[0].a(-4.0F, -4.0F, -4.0F, 8, 8, 8);
        this.b[1] = new bmo(this, 32, 0);
        this.b[1].a(-4.0F, -4.0F, -4.0F, 6, 6, 6);
        this.b[1].c = -8.0F;
        this.b[1].d = 4.0F;
        this.b[2] = new bmo(this, 32, 0);
        this.b[2].a(-4.0F, -4.0F, -4.0F, 6, 6, 6);
        this.b[2].c = 10.0F;
        this.b[2].d = 4.0F;
    }

    public int a() {
        return 32;
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.a(var2, var3, var4, var5, var6, var7, var1);

        for (bmo var11 : this.b) {
            var11.a(var7);
        }

        for (bmo var15 : this.a) {
            var15.a(var7);
        }
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        float var8 = py.b(var3 * 0.1F);
        this.a[1].f = (0.065F + 0.05F * var8) * (float) Math.PI;
        this.a[2].a(-2.0F, 6.9F + py.b(this.a[1].f) * 10.0F, -0.5F + py.a(this.a[1].f) * 10.0F);
        this.a[2].f = (0.265F + 0.1F * var8) * (float) Math.PI;
        this.b[0].g = var4 / (180.0F / (float)Math.PI);
        this.b[0].f = var5 / (180.0F / (float)Math.PI);
    }

    @Override
    public void a(sr var1, float var2, float var3, float var4) {
        xb var5 = (xb)var1;

        for (int var6 = 1; var6 < 3; var6++) {
            this.b[var6].g = (var5.a(var6 - 1) - var1.aM) / (180.0F / (float)Math.PI);
            this.b[var6].f = var5.b(var6 - 1) / (180.0F / (float)Math.PI);
        }
    }
}

