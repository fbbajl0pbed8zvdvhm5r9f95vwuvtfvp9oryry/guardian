import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class any extends akz {
    public static final double[] b = new double[]{-0.0625, 0.0625, 0.1875, 0.3125};
    private static final int[] M = new int[]{1, 2, 3, 4};

    protected any(boolean var1) {
        super(var1);
    }

    @Override
    public boolean a(ahn var1, cw var2, zh var3, de var4, float var5, float var6, float var7) {
        int var8 = var1.g(var2);
        int var9 = (var8 & 12) >> 2;
        var9 = var9 + 1 << 2 & 12;
        var1.a(var2, var9 | var8 & 3, 3);
        return true;
    }

    @Override
    protected int b(int var1) {
        return M[(var1 & 12) >> 2] * 2;
    }

    @Override
    protected akz h() {
        return ajz.aS;
    }

    @Override
    protected akz P() {
        return ajz.aR;
    }

    @Override
    public adm a(int var1, Random var2, int var3) {
        return adp.aW;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public adm c(ahn var1, cw var2) {
        return adp.aW;
    }

    @Override
    public int b() {
        return 15;
    }

    @Override
    public boolean b(ahw var1, cw var2, int var3) {
        return this.c((ahw)var1, var2, var3) > 0;
    }

    @Override
    protected boolean a(aju var1) {
        return d(var1);
    }

    @Override
    public void a(ahn var1, cw var2, aju var3, int var4) {
        super.a(var1, var2, var3, var4);
        this.l(var1, var2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void a(ahn var1, cw var2, Random var3) {
        if (this.a) {
            int var4 = var1.g(var2);
            de var5 = k(var4);
            double var6 = var2.n() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var8 = var2.o() + 0.4F + (var3.nextFloat() - 0.5F) * 0.2;
            double var10 = var2.p() + 0.5F + (var3.nextFloat() - 0.5F) * 0.2;
            double var12 = 0.0;
            double var14 = 0.0;
            if (var3.nextInt(2) == 0) {
                switch (var5) {
                    case d:
                        var14 = -0.3125;
                        break;
                    case c:
                        var14 = 0.3125;
                        break;
                    case f:
                        var12 = -0.3125;
                        break;
                    case e:
                        var12 = 0.3125;
                }
            } else {
                int var16 = (var4 & 12) >> 2;
                switch (var5) {
                    case d:
                        var14 = b[var16];
                        break;
                    case c:
                        var14 = -b[var16];
                        break;
                    case f:
                        var12 = b[var16];
                        break;
                    case e:
                        var12 = -b[var16];
                }
            }

            var1.a("reddust", var6 + var12, var8, var10 + var14, 0.0, 0.0, 0.0);
        }
    }
}

