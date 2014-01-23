import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnn extends bob {
    private ayc a;
    private int aB;

    public bnn(ahn var1, double var2, double var4, double var6, ayc var8) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
        this.v = this.w = this.x = 0.0;
        if (var8 == ayc.h) {
            this.at = 0.0F;
            this.au = 0.0F;
            this.av = 1.0F;
        } else {
            this.at = 1.0F;
            this.au = 0.0F;
            this.av = 0.0F;
        }

        this.k(113);
        this.a(0.01F, 0.01F);
        this.i = 0.06F;
        this.a = var8;
        this.aB = 40;
        this.g = (int)(64.0 / (Math.random() * 0.8 + 0.2));
        this.v = this.w = this.x = 0.0;
    }

    @Override
    public int b(float var1) {
        return this.a == ayc.h ? super.b(var1) : 257;
    }

    @Override
    public float c(float var1) {
        return this.a == ayc.h ? super.c(var1) : 1.0F;
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        if (this.a == ayc.h) {
            this.at = 0.2F;
            this.au = 0.3F;
            this.av = 1.0F;
        } else {
            this.at = 1.0F;
            this.au = 16.0F / (40 - this.aB + 16);
            this.av = 4.0F / (40 - this.aB + 8);
        }

        this.w = this.w - this.i;
        if (this.aB-- > 0) {
            this.v *= 0.02;
            this.w *= 0.02;
            this.x *= 0.02;
            this.k(113);
        } else {
            this.k(112);
        }

        this.d(this.v, this.w, this.x);
        this.v *= 0.98F;
        this.w *= 0.98F;
        this.x *= 0.98F;
        if (this.g-- <= 0) {
            this.E();
        }

        if (this.D) {
            if (this.a == ayc.h) {
                this.E();
                this.o.a("splash", this.s, this.t, this.u, 0.0, 0.0, 0.0);
            } else {
                this.k(114);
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

