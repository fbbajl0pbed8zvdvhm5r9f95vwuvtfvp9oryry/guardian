import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bmc extends bld {
    public bmc() {
        this(0.0F, 0.0F, false);
    }

    public bmc(float var1, float var2, boolean var3) {
        super(var1, 0.0F, 64, var3 ? 32 : 64);
        if (var3) {
            this.c = new bmo(this, 0, 0);
            this.c.a(-4.0F, -10.0F, -4.0F, 8, 6, 8, var1);
            this.c.a(0.0F, 0.0F + var2, 0.0F);
        } else {
            this.c = new bmo(this);
            this.c.a(0.0F, 0.0F + var2, 0.0F);
            this.c.a(0, 32).a(-4.0F, -10.0F, -4.0F, 8, 10, 8, var1);
            this.c.a(24, 32).a(-1.0F, -3.0F, -6.0F, 2, 4, 2, var1);
        }
    }

    @Override
    public void a(float var1, float var2, float var3, float var4, float var5, float var6, ru var7) {
        super.a(var1, var2, var3, var4, var5, var6, var7);
        float var8 = py.a(this.n * (float) Math.PI);
        float var9 = py.a((1.0F - (1.0F - this.n) * (1.0F - this.n)) * (float) Math.PI);
        this.f.h = 0.0F;
        this.g.h = 0.0F;
        this.f.g = -(0.1F - var8 * 0.6F);
        this.g.g = 0.1F - var8 * 0.6F;
        this.f.f = (float) (-Math.PI / 2);
        this.g.f = (float) (-Math.PI / 2);
        this.f.f -= var8 * 1.2F - var9 * 0.4F;
        this.g.f -= var8 * 1.2F - var9 * 0.4F;
        this.f.h = this.f.h + (py.b(var3 * 0.09F) * 0.05F + 0.05F);
        this.g.h = this.g.h - (py.b(var3 * 0.09F) * 0.05F + 0.05F);
        this.f.f = this.f.f + py.a(var3 * 0.067F) * 0.05F;
        this.g.f = this.g.f - py.a(var3 * 0.067F) * 0.05F;
    }
}

