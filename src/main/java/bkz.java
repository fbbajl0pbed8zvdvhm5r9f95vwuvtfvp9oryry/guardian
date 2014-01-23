import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bkz extends bld {
    public boolean a;
    public boolean b;

    public bkz() {
        super(0.0F, -14.0F, 64, 32);
        float var1 = -14.0F;
        float var2 = 0.0F;
        this.d = new bmo(this, 0, 16);
        this.d.a(-4.0F, -8.0F, -4.0F, 8, 8, 8, var2 - 0.5F);
        this.d.a(0.0F, 0.0F + var1, 0.0F);
        this.e = new bmo(this, 32, 16);
        this.e.a(-4.0F, 0.0F, -2.0F, 8, 12, 4, var2);
        this.e.a(0.0F, 0.0F + var1, 0.0F);
        this.f = new bmo(this, 56, 0);
        this.f.a(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.f.a(-3.0F, 2.0F + var1, 0.0F);
        this.g = new bmo(this, 56, 0);
        this.g.i = true;
        this.g.a(-1.0F, -2.0F, -1.0F, 2, 30, 2, var2);
        this.g.a(5.0F, 2.0F + var1, 0.0F);
        this.h = new bmo(this, 56, 0);
        this.h.a(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.h.a(-2.0F, 12.0F + var1, 0.0F);
        this.i = new bmo(this, 56, 0);
        this.i.i = true;
        this.i.a(-1.0F, 0.0F, -1.0F, 2, 30, 2, var2);
        this.i.a(2.0F, 12.0F + var1, 0.0F);
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        this.c.j = true;
        float var8 = -14.0F;
        this.e.f = 0.0F;
        this.e.d = var8;
        this.e.e = -0.0F;
        this.h.f -= 0.0F;
        this.i.f -= 0.0F;
        this.f.f = (float)(this.f.f * 0.5);
        this.g.f = (float)(this.g.f * 0.5);
        this.h.f = (float)(this.h.f * 0.5);
        this.i.f = (float)(this.i.f * 0.5);
        float var9 = 0.4F;
        if (this.f.f > var9) {
            this.f.f = var9;
        }

        if (this.g.f > var9) {
            this.g.f = var9;
        }

        if (this.f.f < -var9) {
            this.f.f = -var9;
        }

        if (this.g.f < -var9) {
            this.g.f = -var9;
        }

        if (this.h.f > var9) {
            this.h.f = var9;
        }

        if (this.i.f > var9) {
            this.i.f = var9;
        }

        if (this.h.f < -var9) {
            this.h.f = -var9;
        }

        if (this.i.f < -var9) {
            this.i.f = -var9;
        }

        if (this.a) {
            this.f.f = -0.5F;
            this.g.f = -0.5F;
            this.f.h = 0.05F;
            this.g.h = -0.05F;
        }

        this.f.e = 0.0F;
        this.g.e = 0.0F;
        this.h.e = 0.0F;
        this.i.e = 0.0F;
        this.h.d = 9.0F + var8;
        this.i.d = 9.0F + var8;
        this.c.e = -0.0F;
        this.c.d = var8 + 1.0F;
        this.d.c = this.c.c;
        this.d.d = this.c.d;
        this.d.e = this.c.e;
        this.d.f = this.c.f;
        this.d.g = this.c.g;
        this.d.h = this.c.h;
        if (this.b) {
            float var10 = 1.0F;
            this.c.d -= var10 * 5.0F;
        }
    }
}

