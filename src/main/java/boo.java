import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class boo extends bob {
    public boo(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4 - 0.125, var6, var8, var10, var12);
        this.at = 0.4F;
        this.au = 0.4F;
        this.av = 0.7F;
        this.k(0);
        this.a(0.01F, 0.01F);
        this.h = this.h * (this.Z.nextFloat() * 0.6F + 0.2F);
        this.v = var8 * 0.0;
        this.w = var10 * 0.0;
        this.x = var12 * 0.0;
        this.g = (int)(16.0 / (Math.random() * 0.8 + 0.2));
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.d(this.v, this.w, this.x);
        if (this.o.c(new cw(this)).o() != ayc.h) {
            this.E();
        }

        if (this.g-- <= 0) {
            this.E();
        }
    }
}

