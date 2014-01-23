import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bns extends bob {
    private int a = 160;
    private boolean aB;
    private boolean aC;
    private final boc aD;
    private float aE;
    private float aF;
    private float aG;
    private boolean aH;

    public bns(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12, boc var14) {
        super(var1, var2, var4, var6);
        this.v = var8;
        this.w = var10;
        this.x = var12;
        this.aD = var14;
        this.h *= 0.75F;
        this.g = 48 + this.Z.nextInt(12);
        this.X = false;
    }

    public void a(boolean var1) {
        this.aB = var1;
    }

    public void f(boolean var1) {
        this.aC = var1;
    }

    public void a(int var1) {
        float var2 = ((var1 & 0xFF0000) >> 16) / 255.0F;
        float var3 = ((var1 & 0xFF00) >> 8) / 255.0F;
        float var4 = ((var1 & 0xFF) >> 0) / 255.0F;
        float var5 = 1.0F;
        this.b(var2 * var5, var3 * var5, var4 * var5);
    }

    public void b(int var1) {
        this.aE = ((var1 & 0xFF0000) >> 16) / 255.0F;
        this.aF = ((var1 & 0xFF00) >> 8) / 255.0F;
        this.aG = ((var1 & 0xFF) >> 0) / 255.0F;
        this.aH = true;
    }

    @Override
    public bbd M() {
        return null;
    }

    @Override
    public boolean V() {
        return false;
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (!this.aC || this.f < this.g / 3 || (this.f + this.g) / 3 % 2 == 0) {
            super.a(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public void m_() {
        this.p = this.s;
        this.q = this.t;
        this.r = this.u;
        if (this.f++ >= this.g) {
            this.E();
        }

        if (this.f > this.g / 2) {
            this.f(1.0F - ((float)this.f - this.g / 2) / this.g);
            if (this.aH) {
                this.at = this.at + (this.aE - this.at) * 0.2F;
                this.au = this.au + (this.aF - this.au) * 0.2F;
                this.av = this.av + (this.aG - this.av) * 0.2F;
            }
        }

        this.k(this.a + (7 - this.f * 8 / this.g));
        this.w -= 0.004;
        this.d(this.v, this.w, this.x);
        this.v *= 0.91F;
        this.w *= 0.91F;
        this.x *= 0.91F;
        if (this.D) {
            this.v *= 0.7F;
            this.x *= 0.7F;
        }

        if (this.aB && this.f < this.g / 2 && (this.f + this.g) % 2 == 0) {
            bns var1 = new bns(this.o, this.s, this.t, this.u, 0.0, 0.0, 0.0, this.aD);
            var1.b(this.at, this.au, this.av);
            var1.f = var1.g / 2;
            if (this.aH) {
                var1.aH = true;
                var1.aE = this.aE;
                var1.aF = this.aF;
                var1.aG = this.aG;
            }

            var1.aC = this.aC;
            this.aD.a(var1);
        }
    }

    @Override
    public int b(float var1) {
        return 15728880;
    }

    @Override
    public float c(float var1) {
        return 1.0F;
    }
}

