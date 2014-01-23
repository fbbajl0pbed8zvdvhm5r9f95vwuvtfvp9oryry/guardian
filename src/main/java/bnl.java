import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bnl extends bob {
    private ru a;
    private int aB;
    private int aC;
    private String aD;

    public bnl(ahn var1, ru var2) {
        this(var1, var2, "crit");
    }

    public bnl(ahn var1, ru var2, String var3) {
        super(var1, var2.s, var2.C.b + var2.N / 2.0F, var2.u, var2.v, var2.w, var2.x);
        this.a = var2;
        this.aC = 3;
        this.aD = var3;
        this.m_();
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void m_() {
        for (int var1 = 0; var1 < 16; var1++) {
            double var2 = this.Z.nextFloat() * 2.0F - 1.0F;
            double var4 = this.Z.nextFloat() * 2.0F - 1.0F;
            double var6 = this.Z.nextFloat() * 2.0F - 1.0F;
            if (!(var2 * var2 + var4 * var4 + var6 * var6 > 1.0)) {
                double var8 = this.a.s + var2 * this.a.M / 4.0;
                double var10 = this.a.C.b + this.a.N / 2.0F + var4 * this.a.N / 4.0;
                double var12 = this.a.u + var6 * this.a.M / 4.0;
                this.o.a(this.aD, var8, var10, var12, var2, var4 + 0.2, var6);
            }
        }

        this.aB++;
        if (this.aB >= this.aC) {
            this.E();
        }
    }

    @Override
    public int a() {
        return 3;
    }
}

