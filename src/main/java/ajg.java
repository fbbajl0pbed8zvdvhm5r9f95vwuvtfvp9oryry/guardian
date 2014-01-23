import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class ajg extends aif {
    protected ajg(int var1) {
        super(var1);
        this.as.z = 2;
        this.as.A = 1;
        this.as.C = 1;
        this.as.D = 8;
        this.as.E = 10;
        this.as.I = 1;
        this.as.y = 4;
        this.as.H = 0;
        this.as.G = 0;
        this.as.B = 5;
        this.ar = 14745518;
        this.at.add(new aii(yn.class, 1, 1, 1));
    }

    @Override
    public asf a(Random var1) {
        return this.aC;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int b(cw var1) {
        double var2 = ae.a(var1.n() * 0.0225, var1.p() * 0.0225);
        return var2 < -0.1 ? 5011004 : 6975545;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int c(cw var1) {
        return 6975545;
    }

    @Override
    public String a(Random var1, cw var2) {
        return alt.a[1];
    }

    @Override
    public void a(ahn var1, Random var2, aju[] var3, byte[] var4, int var5, int var6, double var7) {
        double var9 = ae.a(var5 * 0.25, var6 * 0.25);
        if (var9 > 0.0) {
            int var11 = var5 & 15;
            int var12 = var6 & 15;
            int var13 = var3.length / 256;

            for (int var14 = 255; var14 >= 0; var14--) {
                int var15 = (var12 * 16 + var11) * var13 + var14;
                if (var3[var15] == null || var3[var15].o() != ayc.a) {
                    if (var14 == 62 && var3[var15] != ajz.j) {
                        var3[var15] = ajz.j;
                        if (var9 < 0.12) {
                            var3[var15 + 1] = ajz.bi;
                        }
                    }
                    break;
                }
            }
        }

        this.b(var1, var2, var3, var4, var5, var6, var7);
    }
}

