import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnm extends bob {
    float a;

    public bnm(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6, var8, var10, var12, 1.0F);
    }

    public bnm(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.1F;
        this.w *= 0.1F;
        this.x *= 0.1F;
        this.v += var8 * 0.4;
        this.w += var10 * 0.4;
        this.x += var12 * 0.4;
        this.at = this.au = this.av = (float)(Math.random() * 0.3F + 0.6F);
        this.h *= 0.75F;
        this.h *= var14;
        this.a = this.h;
        this.g = (int)(6.0 / (Math.random() * 0.8 + 0.6));
        this.g = (int)(this.g * var14);
        this.X = false;
        this.k(65);
        this.m_();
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
        this.au = (float)(this.au * 0.96);
        this.av = (float)(this.av * 0.9);
        this.v *= 0.7F;
        this.w *= 0.7F;
        this.x *= 0.7F;
        this.w -= 0.02F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

