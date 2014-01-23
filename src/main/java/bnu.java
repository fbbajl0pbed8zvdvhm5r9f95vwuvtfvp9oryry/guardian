import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnu extends bob {
    private float a;

    public bnu(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.v = this.v * 0.01F + var8;
        this.w = this.w * 0.01F + var10;
        this.x = this.x * 0.01F + var12;
        var2 += (this.Z.nextFloat() - this.Z.nextFloat()) * 0.05F;
        var4 += (this.Z.nextFloat() - this.Z.nextFloat()) * 0.05F;
        var6 += (this.Z.nextFloat() - this.Z.nextFloat()) * 0.05F;
        this.a = this.h;
        this.at = this.au = this.av = 1.0F;
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.2)) + 4;
        this.X = true;
        this.k(48);
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.f + var2) / this.g;
        this.h = this.a * (1.0F - var8 * var8 * 0.5F);
        super.a(var1, var2, var3, var4, var5, var6, var7);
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
        int var4 = var3 & 0xFF;
        int var5 = var3 >> 16 & 0xFF;
        var4 += (int)(var2 * 15.0F * 16.0F);
        if (var4 > 240) {
            var4 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public float c(float var1) {
        float var2 = (this.f + var1) / this.g;
        if (var2 < 0.0F) {
            var2 = 0.0F;
        }

        if (var2 > 1.0F) {
            var2 = 1.0F;
        }

        float var3 = super.c(var1);
        return var3 * var2 + (1.0F - var2);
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
        this.v *= 0.96F;
        this.w *= 0.96F;
        this.x *= 0.96F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

