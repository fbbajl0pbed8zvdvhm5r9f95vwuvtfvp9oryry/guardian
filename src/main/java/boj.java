import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boj extends bob {
    float a;

    public boj(ahn var1, double var2, double var4, double var6, float var8, float var9, float var10) {
        this(var1, var2, var4, var6, 1.0F, var8, var9, var10);
    }

    public boj(ahn var1, double var2, double var4, double var6, float var8, float var9, float var10, float var11) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.1F;
        this.w *= 0.1F;
        this.x *= 0.1F;
        if (var9 == 0.0F) {
            var9 = 1.0F;
        }

        float var12 = (float)Math.random() * 0.4F + 0.6F;
        this.at = ((float)(Math.random() * 0.2F) + 0.8F) * var9 * var12;
        this.au = ((float)(Math.random() * 0.2F) + 0.8F) * var10 * var12;
        this.av = ((float)(Math.random() * 0.2F) + 0.8F) * var11 * var12;
        this.h *= 0.75F;
        this.h *= var8;
        this.a = this.h;
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.g = (int)(this.g * var8);
        this.X = false;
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

        this.k(7 - this.f * 8 / this.g);
        this.d(this.v, this.w, this.x);
        if (this.t == this.q) {
            this.v *= 1.1;
            this.x *= 1.1;
        }

        this.v *= 0.96F;
        this.w *= 0.96F;
        this.x *= 0.96F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

