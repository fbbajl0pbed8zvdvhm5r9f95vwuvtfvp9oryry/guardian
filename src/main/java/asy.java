import java.util.Random;

public class asy extends asr {
    private aju a = ajz.cj;
    private int b;

    public asy(int var1) {
        this.b = var1;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        while (var1.d(var3) && var3.o() > 2) {
            var3 = var3.b();
        }

        if (var1.c(var3) != ajz.aE) {
            return false;
        }

        int var4 = var2.nextInt(this.b - 2) + 2;
        byte var5 = 1;

        for (int var6 = var3.n() - var4; var6 <= var3.n() + var4; var6++) {
            for (int var7 = var3.p() - var4; var7 <= var3.p() + var4; var7++) {
                int var8 = var6 - var3.n();
                int var9 = var7 - var3.p();
                if (var8 * var8 + var9 * var9 <= var4 * var4) {
                    for (int var10 = var3.o() - var5; var10 <= var3.o() + var5; var10++) {
                        cw var11 = new cw(var6, var10, var7);
                        aju var12 = var1.c(var11);
                        if (var12 == ajz.d || var12 == ajz.aE || var12 == ajz.aD) {
                            var1.d(var11, this.a, 0, 2);
                        }
                    }
                }
            }
        }

        return true;
    }
}

