import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnk extends bob {
    public bnk(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, var8, var10, var12);
        this.at = 1.0F;
        this.au = 1.0F;
        this.av = 1.0F;
        this.k(32);
        this.a(0.02F, 0.02F);
        this.h = this.h * (this.Z.nextFloat() * 0.6F + 0.2F);
        this.v = var8 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.w = var10 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.x = var12 * 0.2F + (Math.random() * 2.0 - 1.0) * 0.02F;
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.w += 0.002;
        this.d(this.v, this.w, this.x);
        this.v *= 0.85F;
        this.w *= 0.85F;
        this.x *= 0.85F;
        if (this.o.c(new cw(this)).o() != ayc.h) {
            this.E();
        }

        if (this.g-- <= 0) {
            this.E();
        }
    }
}

