import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnr extends bob {
    protected bnr(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6);
        this.g = 4;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        float var8 = 0.25F;
        float var9 = var8 + 0.25F;
        float var10 = 0.125F;
        float var11 = var10 + 0.25F;
        float var12 = 7.1F * py.a((this.f + var2 - 1.0F) * 0.25F * (float) Math.PI);
        this.aw = 0.6F - (this.f + var2 - 1.0F) * 0.25F * 0.5F;
        float var13 = (float)(this.p + (this.s - this.p) * var2 - ay);
        float var14 = (float)(this.q + (this.t - this.q) * var2 - az);
        float var15 = (float)(this.r + (this.u - this.r) * var2 - aA);
        var1.a(this.at, this.au, this.av, this.aw);
        var1.a(var13 - var3 * var12 - var6 * var12, var14 - var4 * var12, var15 - var5 * var12 - var7 * var12, var9, var11);
        var1.a(var13 - var3 * var12 + var6 * var12, var14 + var4 * var12, var15 - var5 * var12 + var7 * var12, var9, var10);
        var1.a(var13 + var3 * var12 + var6 * var12, var14 + var4 * var12, var15 + var5 * var12 + var7 * var12, var8, var10);
        var1.a(var13 + var3 * var12 - var6 * var12, var14 - var4 * var12, var15 + var5 * var12 - var7 * var12, var8, var11);
    }
}

