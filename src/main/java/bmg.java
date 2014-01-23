import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bmg extends bld {
    public bmg() {
        this(0.0F, false);
    }

    protected bmg(float var1, float var2, int var3, int var4) {
        super(var1, var2, var3, var4);
    }

    public bmg(float var1, boolean var2) {
        super(var1, 0.0F, 64, var2 ? 32 : 64);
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

