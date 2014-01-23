import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class bll extends bld {
    private bmo a;
    private bmo b;
    private bmo t;
    private bmo u;
    private bmo v;
    private bmo w;
    private bmo x = new bmo(this, 24, 0);

    public bll(float var1) {
        super(var1, 0.0F, 64, 64);
        this.x.a(-3.0F, -6.0F, -1.0F, 6, 6, 1, var1);
        this.w = new bmo(this, 0, 0);
        this.w.b(64, 32);
        this.w.a(-5.0F, 0.0F, -1.0F, 10, 16, 1, var1);
        this.g = new bmo(this, 32, 48);
        this.g.a(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1);
        this.g.a(5.0F, 2.0F, 0.0F);
        this.i = new bmo(this, 16, 48);
        this.i.a(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1);
        this.i.a(1.9F, 12.0F, 0.0F);
        this.a = new bmo(this, 48, 48);
        this.a.a(-1.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.a.a(5.0F, 2.0F, 0.0F);
        this.b = new bmo(this, 40, 32);
        this.b.a(-3.0F, -2.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.b.a(-5.0F, 2.0F, 0.0F);
        this.t = new bmo(this, 0, 48);
        this.t.a(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.t.a(1.9F, 12.0F, 0.0F);
        this.u = new bmo(this, 0, 32);
        this.u.a(-2.0F, 0.0F, -2.0F, 4, 12, 4, var1 + 0.25F);
        this.u.a(-1.9F, 12.0F, 0.0F);
        this.v = new bmo(this, 16, 32);
        this.v.a(-4.0F, 0.0F, -2.0F, 8, 12, 4, var1 + 0.25F);
        this.v.a(0.0F, 0.0F, 0.0F);
    }

    @Override
    public void a(ru var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        if (this.q) {
            float var8 = 2.0F;
            GL11.glPushMatrix();
            GL11.glScalef(1.0F / var8, 1.0F / var8, 1.0F / var8);
            GL11.glTranslatef(0.0F, 24.0F * var7, 0.0F);
            this.t.a(var7);
            this.u.a(var7);
            this.a.a(var7);
            this.b.a(var7);
            this.v.a(var7);
            GL11.glPopMatrix();
        } else {
            this.t.a(var7);
            this.u.a(var7);
            this.a.a(var7);
            this.b.a(var7);
            this.v.a(var7);
        }
    }

    public void a(float var1) {
        a(this.c, this.x);
        this.x.c = 0.0F;
        this.x.d = 0.0F;
        this.x.a(var1);
    }

    public void b(float var1) {
        this.w.a(var1);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        zh var8 = (zh)var7;
        this.d.j = var8.a(zl.g);
        this.v.j = var8.a(zl.b);
        this.t.j = var8.a(zl.e);
        this.u.j = var8.a(zl.f);
        this.a.j = var8.a(zl.c);
        this.b.j = var8.a(zl.d);
        a(this.i, this.t);
        a(this.h, this.u);
        a(this.g, this.a);
        a(this.f, this.b);
        a(this.e, this.v);
    }

    public void a() {
        this.f.a(0.0625F);
        this.b.a(0.0625F);
    }
}

