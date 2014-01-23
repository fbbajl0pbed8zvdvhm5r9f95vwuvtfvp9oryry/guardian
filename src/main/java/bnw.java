import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnw extends bob {
    float a;

    public bnw(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        this(var1, var2, var4, var6, var8, var10, var12, 2.0F);
    }

    public bnw(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12, float var14) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.01F;
        this.w *= 0.01F;
        this.x *= 0.01F;
        this.w += 0.1;
        this.h *= 0.75F;
        this.h *= var14;
        this.a = this.h;
        this.g = 16;
        this.X = false;
        this.k(80);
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

        this.v *= 0.86F;
        this.w *= 0.86F;
        this.x *= 0.86F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

