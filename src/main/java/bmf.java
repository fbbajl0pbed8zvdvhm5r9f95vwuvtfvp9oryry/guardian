import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bmf extends bli {
    public bmo a;
    public bmo b;
    public bmo c;
    public bmo d;
    public bmo e;
    public bmo f;
    bmo g;
    bmo h;

    public bmf() {
        float var1 = 0.0F;
        float var2 = 13.5F;
        this.a = new bmo(this, 0, 0);
        this.a.a(-3.0F, -3.0F, -2.0F, 6, 6, 4, var1);
        this.a.a(-1.0F, var2, -7.0F);
        this.b = new bmo(this, 18, 14);
        this.b.a(-4.0F, -2.0F, -3.0F, 6, 9, 6, var1);
        this.b.a(0.0F, 14.0F, 2.0F);
        this.h = new bmo(this, 21, 0);
        this.h.a(-4.0F, -3.0F, -3.0F, 8, 6, 7, var1);
        this.h.a(-1.0F, 14.0F, 2.0F);
        this.c = new bmo(this, 0, 18);
        this.c.a(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.c.a(-2.5F, 16.0F, 7.0F);
        this.d = new bmo(this, 0, 18);
        this.d.a(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.d.a(0.5F, 16.0F, 7.0F);
        this.e = new bmo(this, 0, 18);
        this.e.a(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.e.a(-2.5F, 16.0F, -4.0F);
        this.f = new bmo(this, 0, 18);
        this.f.a(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.f.a(0.5F, 16.0F, -4.0F);
        this.g = new bmo(this, 9, 18);
        this.g.a(-1.0F, 0.0F, -1.0F, 2, 8, 2, var1);
        this.g.a(-1.0F, 12.0F, 8.0F);
        this.a.a(16, 14).a(-3.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.a.a(16, 14).a(1.0F, -5.0F, 0.0F, 2, 2, 1, var1);
        this.a.a(0, 10).a(-1.5F, 0.0F, -5.0F, 3, 3, 4, var1);
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.a(var2, var3, var4, var5, var6, var7, var1);
        if (this.q) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, 5.0F * var7, 2.0F * var7);
            this.a.b(var7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.b.a(var7);
            this.c.a(var7);
            this.d.a(var7);
            this.e.a(var7);
            this.f.a(var7);
            this.g.b(var7);
            this.h.a(var7);
            GL11.glPopMatrix();
        } else {
            this.a.b(var7);
            this.b.a(var7);
            this.c.a(var7);
            this.d.a(var7);
            this.e.a(var7);
            this.f.a(var7);
            this.g.b(var7);
            this.h.a(var7);
        }
    }

    @Override
    public void a(sr var1, float var2, float var3, float var4) {
        wu var5 = (wu)var1;
        if (var5.cj()) {
            this.g.g = 0.0F;
        } else {
            this.g.g = py.b(var2 * 0.6662F) * 1.4F * var3;
        }

        if (var5.cb()) {
            this.h.a(-1.0F, 16.0F, -3.0F);
            this.h.f = (float) (Math.PI * 2.0 / 5.0);
            this.h.g = 0.0F;
            this.b.a(0.0F, 18.0F, 0.0F);
            this.b.f = (float) (Math.PI / 4);
            this.g.a(-1.0F, 21.0F, 6.0F);
            this.c.a(-2.5F, 22.0F, 2.0F);
            this.c.f = (float) (Math.PI * 3.0 / 2.0);
            this.d.a(0.5F, 22.0F, 2.0F);
            this.d.f = (float) (Math.PI * 3.0 / 2.0);
            this.e.f = 5.811947F;
            this.e.a(-2.49F, 17.0F, -4.0F);
            this.f.f = 5.811947F;
            this.f.a(0.51F, 17.0F, -4.0F);
        } else {
            this.b.a(0.0F, 14.0F, 2.0F);
            this.b.f = (float) (Math.PI / 2);
            this.h.a(-1.0F, 14.0F, -3.0F);
            this.h.f = this.b.f;
            this.g.a(-1.0F, 12.0F, 8.0F);
            this.c.a(-2.5F, 16.0F, 7.0F);
            this.d.a(0.5F, 16.0F, 7.0F);
            this.e.a(-2.5F, 16.0F, -4.0F);
            this.f.a(0.5F, 16.0F, -4.0F);
            this.c.f = py.b(var2 * 0.6662F) * 1.4F * var3;
            this.d.f = py.b(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.e.f = py.b(var2 * 0.6662F + (float) Math.PI) * 1.4F * var3;
            this.f.f = py.b(var2 * 0.6662F) * 1.4F * var3;
        }

        this.a.h = var5.p(var4) + var5.h(var4, 0.0F);
        this.h.h = var5.h(var4, -0.08F);
        this.b.h = var5.h(var4, -0.16F);
        this.g.h = var5.h(var4, -0.2F);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.a.f = var5 / (180.0F / (float)Math.PI);
        this.a.g = var4 / (180.0F / (float)Math.PI);
        this.g.f = var3;
    }
}

