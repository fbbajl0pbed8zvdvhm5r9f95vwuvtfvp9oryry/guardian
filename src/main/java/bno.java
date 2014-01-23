import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bno extends bob {
    private float a;
    private double aB;
    private double aC;
    private double aD;

    public bno(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.v = var8;
        this.w = var10;
        this.x = var12;
        this.aB = this.s = var2;
        this.aC = this.t = var4;
        this.aD = this.u = var6;
        float var14 = this.Z.nextFloat() * 0.6F + 0.4F;
        this.a = this.h = this.Z.nextFloat() * 0.5F + 0.2F;
        this.at = this.au = this.av = 1.0F * var14;
        this.au *= 0.9F;
        this.at *= 0.9F;
        this.g = (int)(Math.random() * 10.0) + 30;
        this.X = true;
        this.k((int)(Math.random() * 26.0 + 1.0 + 224.0));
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
        var3 *= var3;
        var3 *= var3;
        return var2 * (1.0F - var3) + var3;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        float var1 = (float)this.f / this.g;
        var1 = 1.0F - var1;
        float var2 = 1.0F - var1;
        var2 *= var2;
        var2 *= var2;
        this.s = this.aB + this.v * var1;
        this.t = this.aC + this.w * var1 - var2 * 1.2F;
        this.u = this.aD + this.x * var1;
        if (this.f++ >= this.g) {
            this.E();
        }
    }
}

