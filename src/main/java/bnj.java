import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnj extends bob {
    public bnj(ahn var1, double var2, double var4, double var6, adm var8) {
        this(var1, var2, var4, var6, var8, 0);
    }

    public bnj(ahn var1, double var2, double var4, double var6, adm var8, int var9) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.a(var8.b_(var9));
        this.at = this.au = this.av = 1.0F;
        this.i = ajz.aE.I;
        this.h /= 2.0F;
    }

    public bnj(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12, adm var14, int var15) {
        this(var1, var2, var4, var6, var14, var15);
        this.v *= 0.1F;
        this.w *= 0.1F;
        this.x *= 0.1F;
        this.v += var8;
        this.w += var10;
        this.x += var12;
    }

    @Override
    public int a() {
        return 2;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = (this.b + this.d / 4.0F) / 16.0F;
        float var9 = var8 + 0.015609375F;
        float var10 = (this.c + this.e / 4.0F) / 16.0F;
        float var11 = var10 + 0.015609375F;
        float var12 = 0.1F * this.h;
        if (this.ax != null) {
            var8 = this.ax.a(this.d / 4.0F * 16.0F);
            var9 = this.ax.a((this.d + 1.0F) / 4.0F * 16.0F);
            var10 = this.ax.b(this.e / 4.0F * 16.0F);
            var11 = this.ax.b((this.e + 1.0F) / 4.0F * 16.0F);
        }

        float var13 = (float)(this.p + (this.s - this.p) * var2 - ay);
        float var14 = (float)(this.q + (this.t - this.q) * var2 - az);
        float var15 = (float)(this.r + (this.u - this.r) * var2 - aA);
        var1.b(this.at, this.au, this.av);
        var1.a(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var8, var11);
        var1.a(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var8, var10);
        var1.a(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var9, var10);
        var1.a(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var9, var11);
    }
}

