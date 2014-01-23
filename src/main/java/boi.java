import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boi extends bob {
    private float a;
    private double aB;
    private double aC;
    private double aD;

    public boi(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.v = var8;
        this.w = var10;
        this.x = var12;
        this.aB = this.s = var2;
        this.aC = this.t = var4;
        this.aD = this.u = var6;
        float var14 = this.Z.nextFloat() * 0.6F + 0.4F;
        this.a = this.h = this.Z.nextFloat() * 0.2F + 0.5F;
        this.at = this.au = this.av = 1.0F * var14;
        this.au *= 0.3F;
        this.at *= 0.9F;
        this.g = (int)(Math.random() * 10.0) + 40;
        this.X = true;
        this.k((int)(Math.random() * 8.0));
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.f + var2) / this.g;
        var8 = 1.0F - var8;
        var8 *= var8;
        var8 = 1.0F - var8;
        this.h = this.a * var8;
        super.a(var1, var2, var3, var4, var5, var6, var7);
    }

    @Override
    public int b(float var1) {
        int var2 = super.b(var1);
        float var3 = (float)this.f / this.g;
        var3 *= var3;
        var3 *= var3;
        int var4 = var2 & 0xFF;
        int var5 = var2 >> 16 & 0xFF;
        var5 += (int)(var3 * 15.0F * 16.0F);
        if (var5 > 240) {
            var5 = 240;
        }

        return var4 | var5 << 16;
    }

    @Override
    public float c(float var1) {
        float var2 = super.c(var1);
        float var3 = (float)this.f / this.g;
        var3 = var3 * var3 * var3 * var3;
        return var2 * (1.0F - var3) + var3;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        float var1 = (float)this.f / this.g;
        float var2 = var1;
        var1 = -var1 + var1 * var1 * 2.0F;
        var1 = 1.0F - var1;
        this.s = this.aB + this.v * var1;
        this.t = this.aC + this.w * var1 + (1.0F - var2);
        this.u = this.aD + this.x * var1;
        if (this.f++ >= this.g) {
            this.E();
        }
    }
}

