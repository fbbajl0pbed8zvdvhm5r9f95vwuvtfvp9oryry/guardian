import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class bny extends bob {
    private int a;
    private int aB = 8;

    public bny(ahn var1, double var2, double var4, double var6, double var8, double var10, double var12) {
        super(var1, var2, var4, var6, 0.0, 0.0, 0.0);
    }

    @Override
    public void a(bpw var1, float var2, float var3, float var4, float var5, float var6, float var7) {
    }

    @Override
    public void m_() {
        for (int var1 = 0; var1 < 6; var1++) {
            double var2 = this.s + (this.Z.nextDouble() - this.Z.nextDouble()) * 4.0;
            double var4 = this.t + (this.Z.nextDouble() - this.Z.nextDouble()) * 4.0;
            double var6 = this.u + (this.Z.nextDouble() - this.Z.nextDouble()) * 4.0;
            this.o.a("largeexplode", var2, var4, var6, (float)this.a / this.aB, 0.0, 0.0);
        }

        this.a++;
        if (this.a == this.aB) {
            this.E();
        }
    }

    @Override
    public int a() {
        return 1;
    }
}

