import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bou extends bob {
    public bou(ahn var1, double var2, double var4, double var6) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v *= 0.3F;
        this.w = Math.random() * 0.2F + 0.1F;
        this.x *= 0.3F;
        this.at = 1.0F;
        this.au = 1.0F;
        this.av = 1.0F;
        this.k(19 + this.Z.nextInt(4));
        this.a(0.01F, 0.01F);
        this.i = 0.06F;
        this.g = (int)(8.0 / (Math.random() * 0.8 + 0.2));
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
        if (this.g-- <= 0) {
            this.E();
        }

        if (this.D) {
            if (Math.random() < 0.5) {
                this.E();
            }

            this.v *= 0.7F;
            this.x *= 0.7F;
        }

        cw var1 = new cw(this);
        ayc var2 = this.o.c(var1).o();
        if (var2.d() || var2.a()) {
            double var3 = py.c(this.t) + 1 - amo.b(this.o.g(var1));
            if (this.t < var3) {
                this.E();
            }
        }
    }
}

