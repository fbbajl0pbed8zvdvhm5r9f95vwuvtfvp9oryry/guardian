import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bkr extends bli {
    private bmo a;
    private bmo b;
    private bmo c;
    private bmo d;
    private bmo e;
    private bmo f;

    public bkr() {
        this.r = 64;
        this.s = 64;
        this.a = new bmo(this, 0, 0);
        this.a.a(-3.0F, -3.0F, -3.0F, 6, 6, 6);
        bmo var1 = new bmo(this, 24, 0);
        var1.a(-4.0F, -6.0F, -2.0F, 3, 4, 1);
        this.a.a(var1);
        bmo var2 = new bmo(this, 24, 0);
        var2.i = true;
        var2.a(1.0F, -6.0F, -2.0F, 3, 4, 1);
        this.a.a(var2);
        this.b = new bmo(this, 0, 16);
        this.b.a(-3.0F, 4.0F, -3.0F, 6, 12, 6);
        this.b.a(0, 34).a(-5.0F, 16.0F, 0.0F, 10, 6, 1);
        this.c = new bmo(this, 42, 0);
        this.c.a(-12.0F, 1.0F, 1.5F, 10, 16, 1);
        this.e = new bmo(this, 24, 16);
        this.e.a(-12.0F, 1.0F, 1.5F);
        this.e.a(-8.0F, 1.0F, 0.0F, 8, 12, 1);
        this.d = new bmo(this, 42, 0);
        this.d.i = true;
        this.d.a(2.0F, 1.0F, 1.5F, 10, 16, 1);
        this.f = new bmo(this, 24, 16);
        this.f.i = true;
        this.f.a(12.0F, 1.0F, 1.5F);
        this.f.a(0.0F, 1.0F, 0.0F, 8, 12, 1);
        this.b.a(this.c);
        this.b.a(this.d);
        this.c.a(this.e);
        this.d.a(this.f);
    }

    public int a() {
        return 36;
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.a(var2, var3, var4, var5, var6, var7, var1);
        this.a.a(var7);
        this.b.a(var7);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        if (((wd)var7).bQ()) {
            float var8 = 180.0F / (float)Math.PI;
            this.a.f = var5 / (180.0F / (float)Math.PI);
            this.a.g = (float) Math.PI - var4 / (180.0F / (float)Math.PI);
            this.a.h = (float) Math.PI;
            this.a.a(0.0F, -2.0F, 0.0F);
            this.c.a(-3.0F, 0.0F, 3.0F);
            this.d.a(3.0F, 0.0F, 3.0F);
            this.b.f = (float) Math.PI;
            this.c.f = (float) (-Math.PI / 20);
            this.c.g = (float) (-Math.PI * 2.0 / 5.0);
            this.e.g = -1.7278761F;
            this.d.f = this.c.f;
            this.d.g = -this.c.g;
            this.f.g = -this.e.g;
        } else {
            float var9 = 180.0F / (float)Math.PI;
            this.a.f = var5 / (180.0F / (float)Math.PI);
            this.a.g = var4 / (180.0F / (float)Math.PI);
            this.a.h = 0.0F;
            this.a.a(0.0F, 0.0F, 0.0F);
            this.c.a(0.0F, 0.0F, 0.0F);
            this.d.a(0.0F, 0.0F, 0.0F);
            this.b.f = (float) (Math.PI / 4) + py.b(var3 * 0.1F) * 0.15F;
            this.b.g = 0.0F;
            this.c.g = py.b(var3 * 1.3F) * (float) Math.PI * 0.25F;
            this.d.g = -this.c.g;
            this.e.g = this.c.g * 0.5F;
            this.f.g = -this.c.g * 0.5F;
        }
    }
}

