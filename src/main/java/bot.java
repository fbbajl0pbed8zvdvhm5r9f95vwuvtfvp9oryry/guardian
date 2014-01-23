import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bot extends bob {
    public bot(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.3F;
        this.w = Math.random() * 0.2F + 0.1F;
        this.x *= 0.3F;
        this.at = 1.0F;
        this.au = 1.0F;
        this.av = 1.0F;
        this.k(19);
        this.a(0.01F, 0.01F);
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.2));
        this.i = 0.0F;
        this.v = var8;
        this.w = var10;
        this.x = var12;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        this.w = this.w - this.i;
        this.d(this.v, this.w, this.x);
        this.v *= 0.98F;
        this.w *= 0.98F;
        this.x *= 0.98F;
        int var1 = 60 - this.g;
        float var2 = var1 * 0.001F;
        this.a(var2, var2);
        this.k(19 + var1 % 4);
        if (this.g-- <= 0) {
            this.E();
        }
    }
}

