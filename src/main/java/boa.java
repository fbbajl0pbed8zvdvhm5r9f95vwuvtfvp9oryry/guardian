import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boa extends bob {
    float a;

    public boa(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6, var8, var10, var12, 2.0F);
    }

    public boa(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.01F;
        this.w *= 0.01F;
        this.x *= 0.01F;
        this.w += 0.2;
        this.at = py.a(((float)var8 + 0.0F) * (float) Math.PI * 2.0F) * 0.65F + 0.35F;
        this.au = py.a(((float)var8 + 0.33333334F) * (float) Math.PI * 2.0F) * 0.65F + 0.35F;
        this.av = py.a(((float)var8 + 0.6666667F) * (float) Math.PI * 2.0F) * 0.65F + 0.35F;
        this.h *= 0.75F;
        this.h *= var14;
        this.a = this.h;
        this.g = 6;
        this.X = false;
        this.k(64);
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.f + var2) / this.g * 32.0F;
        if (var8 < 0.0F) {
            var8 = 0.0F;
        }

        if (var8 > 1.0F) {
            var8 = 1.0F;
        }

        this.h = this.a * var8;
        super.a(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        if (this.f++ >= this.g) {
            this.E();
        }

        this.d(this.v, this.w, this.x);
        if (this.t == this.q) {
            this.v *= 1.1;
            this.x *= 1.1;
        }

        this.v *= 0.66F;
        this.w *= 0.66F;
        this.x *= 0.66F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

