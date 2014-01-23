import java.util.Random;

public class asj extends asr {
    private aju a;
    private int b;

    public asj(aju var1, int var2) {
        super(false);
        this.a = var1;
        this.b = var2;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        while (var3.o() > 3) {
            if (!var1.d(var3.b())) {
                aju var4 = var1.c(var3.b());
                if (var4 == ajz.c || var4 == ajz.d || var4 == ajz.b) {
                    break;
                }
            }

            var3 = var3.b();
        }

        if (var3.o() <= 3) {
            return false;
        }

        int var16 = this.b;

        for (int var5 = 0; var16 >= 0 && var5 < 3; var5++) {
            int var6 = var16 + var2.nextInt(2);
            int var7 = var16 + var2.nextInt(2);
            int var8 = var16 + var2.nextInt(2);
            float var9 = (var6 + var7 + var8) * 0.333F + 0.5F;

            for (int var10 = var3.n() - var6; var10 <= var3.n() + var6; var10++) {
                for (int var11 = var3.p() - var8; var11 <= var3.p() + var8; var11++) {
                    for (int var12 = var3.o() - var7; var12 <= var3.o() + var7; var12++) {
                        float var13 = var10 - var3.n();
                        float var14 = var11 - var3.p();
                        float var15 = var12 - var3.o();
                        if (!(var13 * var13 + var14 * var14 + var15 * var15 > var9 * var9)) {
                            var1.d(new cw(var10, var12, var11), this.a, 0, 4);
                        }
                    }
                }
            }

            var3 = var3.a(-(var16 + 1) + var2.nextInt(2 + var16 * 2), 0 - var2.nextInt(2), -(var16 + 1) + var2.nextInt(2 + var16 * 2));
        }

        return true;
    }
}

