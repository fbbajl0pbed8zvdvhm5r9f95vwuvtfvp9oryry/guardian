import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnz extends bob {
    private float a;

    public bnz(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.8F;
        this.w *= 0.8F;
        this.x *= 0.8F;
        this.w = this.Z.nextFloat() * 0.4F + 0.05F;
        this.at = this.au = this.av = 1.0F;
        this.h = this.h * (this.Z.nextFloat() * 2.0F + 0.2F);
        this.a = this.h;
        this.g = (int)(16.0 / (Math.random() * 0.8 + 0.2));
        this.X = false;
        this.k(49);
    }

    @Override
    public int b(float var1) {
        float var2 = (this.f + var1) / this.g;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        int var3 = super.b(var1);
        short var4 = 240;
        int var5 = var3 >> 16 & 0xFF;
        return var4 | var5 << 16;
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.f + var2) / this.g;
        this.h = this.a * (1.0F - var8 * var8);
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

        float var1 = (float)this.f / this.g;
        if (this.Z.nextFloat() > var1) {
            this.o.a("smoke", this.s, this.t, this.u, this.v, this.w, this.x);
        }

        this.w -= 0.03;
        this.d(this.v, this.w, this.x);
        this.v *= 0.999F;
        this.w *= 0.999F;
        this.x *= 0.999F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

