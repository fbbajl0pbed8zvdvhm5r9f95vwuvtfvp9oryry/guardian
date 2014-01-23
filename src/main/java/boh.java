import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boh extends bob {
    float a;

    public boh(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        float var14 = 2.5F;
        this.v *= 0.1F;
        this.w *= 0.1F;
        this.x *= 0.1F;
        this.v += var8;
        this.w += var10;
        this.x += var12;
        this.at = this.au = this.av = 1.0F - (float)(Math.random() * 0.3F);
        this.h *= 0.75F;
        this.h *= var14;
        this.a = this.h;
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.3));
        this.g = (int)(this.g * var14);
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
        this.v *= 0.96F;
        this.w *= 0.96F;
        this.x *= 0.96F;
        zh var1 = this.o.a(this, 2.0);
        if (var1 != null && this.t > var1.C.b) {
            this.t = this.t + (var1.C.b - this.t) * 0.2;
            this.w = this.w + (var1.w - this.w) * 0.2;
            this.b(this.s, this.t, this.u);
        }

        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

