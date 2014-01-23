import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bld extends bli {
    public bmo c;
    public bmo d;
    public bmo e;
    public bmo f;
    public bmo g;
    public bmo h;
    public bmo i;
    public int j;
    public int k;
    public boolean l;
    public boolean m;

    public bld() {
        this(0.0F);
    }

    public bld(float var1) {
        this(var1, 0.0F, 64, 32);
    }

    public bld(float var1, float var2, int var3, int var4) {
        this.r = var3;
        this.s = var4;
        this.c = new bmo(this, 0, 0);
        this.c.a(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1);
        this.c.a(0.0F, 0.0F + var2, 0.0F);
        this.d = new bmo(this, 32, 0);
        this.d.a(-4.0F, -8.0F, -4.0F, 8, 8, 8, var1 + 0.5F);
        this.d.a(0.0F, 0.0F + var2, 0.0F);
        this.e = new bmo(this, 16, 16);
        this.e.a(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1);
        this.e.a(0.0F, 0.0F + var2, 0.0F);
        this.f = new bmo(this, 40, 16);
        this.f.a(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.f.a(-5.0F, 2.0F + var2, 0.0F);
        this.g = new bmo(this, 40, 16);
        this.g.i = true;
        this.g.a(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.g.a(5.0F, 2.0F + var2, 0.0F);
        this.h = new bmo(this, 0, 16);
        this.h.a(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.h.a(-1.9F, 12.0F + var2, 0.0F);
        this.i = new bmo(this, 0, 16);
        this.i.i = true;
        this.i.a(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.i.a(1.9F, 12.0F + var2, 0.0F);
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        this.a(var2, var3, var4, var5, var6, var7, var1);
        if (this.q) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glScalef(1.5F / var8, 1.5F / var8, 1.5F / var8);
            GL11.glTranslatef(0.0F, 16.0F * var7, 0.0F);
            this.c.a(var7);
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.e.a(var7);
            this.f.a(var7);
            this.g.a(var7);
            this.h.a(var7);
            this.i.a(var7);
            this.d.a(var7);
            GL11.glPopMatrix();
        } else {
            this.c.a(var7);
            this.e.a(var7);
            this.f.a(var7);
            this.g.a(var7);
            this.h.a(var7);
            this.i.a(var7);
            this.d.a(var7);
        }
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        this.c.g = var4 / (180.0F / (float)Math.PI);
        this.c.f = var5 / (180.0F / (float)Math.PI);
        this.f.f = py.b(var1 * 0.6662F + (float) Math.PI) * 2.0F * var2 * 0.5F;
        this.g.f = py.b(var1 * 0.6662F) * 2.0F * var2 * 0.5F;
        this.f.h = 0.0F;
        this.g.h = 0.0F;
        this.h.f = py.b(var1 * 0.6662F) * 1.4F * var2;
        this.i.f = py.b(var1 * 0.6662F + (float) Math.PI) * 1.4F * var2;
        this.h.g = 0.0F;
        this.i.g = 0.0F;
        if (this.o) {
            this.f.f += (float) (-Math.PI / 5);
            this.g.f += (float) (-Math.PI / 5);
            this.h.f = (float) (-Math.PI * 2.0 / 5.0);
            this.i.f = (float) (-Math.PI * 2.0 / 5.0);
            this.h.g = (float) (Math.PI / 10);
            this.i.g = (float) (-Math.PI / 10);
        }

        if (this.j != 0) {
            this.g.f = this.g.f * 0.5F - (float) (Math.PI / 10) * this.j;
        }

        if (this.k != 0) {
            this.f.f = this.f.f * 0.5F - (float) (Math.PI / 10) * this.k;
        }

        this.f.g = 0.0F;
        this.g.g = 0.0F;
        if (this.n > -9990.0F) {
            float var8 = this.n;
            this.e.g = py.a(py.c(var8) * (float) Math.PI * 2.0F) * 0.2F;
            this.f.e = py.a(this.e.g) * 5.0F;
            this.f.c = -py.b(this.e.g) * 5.0F;
            this.g.e = -py.a(this.e.g) * 5.0F;
            this.g.c = py.b(this.e.g) * 5.0F;
            this.f.g = this.f.g + this.e.g;
            this.g.g = this.g.g + this.e.g;
            this.g.f = this.g.f + this.e.g;
            var8 = 1.0F - this.n;
            var8 *= var8;
            var8 *= var8;
            var8 = 1.0F - var8;
            float var9 = py.a(var8 * (float) Math.PI);
            float var10 = py.a(this.n * (float) Math.PI) * -(this.c.f - 0.7F) * 0.75F;
            this.f.f = (float)(this.f.f - (var9 * 1.2 + var10));
            this.f.g = this.f.g + this.e.g * 2.0F;
            this.f.h = py.a(this.n * (float) Math.PI) * -0.4F;
        }

        if (this.l) {
            this.e.f = 0.5F;
            this.f.f += 0.4F;
            this.g.f += 0.4F;
            this.h.e = 4.0F;
            this.i.e = 4.0F;
            this.h.d = 9.0F;
            this.i.d = 9.0F;
            this.c.d = 1.0F;
        } else {
            this.e.f = 0.0F;
            this.h.e = 0.1F;
            this.i.e = 0.1F;
            this.h.d = 12.0F;
            this.i.d = 12.0F;
            this.c.d = 0.0F;
        }

        this.f.h = this.f.h + (py.b(var3 * 0.09F) * 0.05F + 0.05F);
        this.g.h = this.g.h - (py.b(var3 * 0.09F) * 0.05F + 0.05F);
        this.f.f = this.f.f + py.a(var3 * 0.067F) * 0.05F;
        this.g.f = this.g.f - py.a(var3 * 0.067F) * 0.05F;
        if (this.m) {
            float var15 = 0.0F;
            float var16 = 0.0F;
            this.f.h = 0.0F;
            this.g.h = 0.0F;
            this.f.g = -(0.1F - var15 * 0.6F) + this.c.g;
            this.g.g = 0.1F - var15 * 0.6F + this.c.g + 0.4F;
            this.f.f = (float) (-Math.PI / 2) + this.c.f;
            this.g.f = (float) (-Math.PI / 2) + this.c.f;
            this.f.f -= var15 * 1.2F - var16 * 0.4F;
            this.g.f -= var15 * 1.2F - var16 * 0.4F;
            this.f.h = this.f.h + (py.b(var3 * 0.09F) * 0.05F + 0.05F);
            this.g.h = this.g.h - (py.b(var3 * 0.09F) * 0.05F + 0.05F);
            this.f.f = this.f.f + py.a(var3 * 0.067F) * 0.05F;
            this.g.f = this.g.f - py.a(var3 * 0.067F) * 0.05F;
        }

        a(this.c, this.d);
    }
}

