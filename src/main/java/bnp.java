import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnp extends bob {
    public bnp(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.v = var8 + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.w = var10 + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.x = var12 + (Math.random() * 2.0 - 1.0) * 0.05F;
        this.at = this.au = this.av = this.Z.nextFloat() * 0.3F + 0.7F;
        this.h = this.Z.nextFloat() * this.Z.nextFloat() * 6.0F + 1.0F;
        this.g = (int)(16.0 / (this.Z.nextFloat() * 0.8 + 0.2)) + 2;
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
        this.w += 0.004;
        this.d(this.v, this.w, this.x);
        this.v *= 0.9F;
        this.w *= 0.9F;
        this.x *= 0.9F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }
    }
}

