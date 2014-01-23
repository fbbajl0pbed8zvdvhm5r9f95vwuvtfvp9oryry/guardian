import java.util.Random;

public class ato extends asr {
    private aju a;

    public ato(aju var1) {
        this.a = var1;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        if (var1.d(var3) && var1.c(var3.b()) == this.a) {
            int var4 = var2.nextInt(32) + 6;
            int var5 = var2.nextInt(4) + 1;

            for (int var6 = var3.n() - var5; var6 <= var3.n() + var5; var6++) {
                for (int var7 = var3.p() - var5; var7 <= var3.p() + var5; var7++) {
                    int var8 = var6 - var3.n();
                    int var9 = var7 - var3.p();
                    if (var8 * var8 + var9 * var9 <= var5 * var5 + 1 && var1.c(new cw(var6, var3.o() - 1, var7)) != this.a) {
                        return false;
                    }
                }
            }

            for (int var11 = var3.o(); var11 < var3.o() + var4 && var11 < 256; var11++) {
                for (int var13 = var3.n() - var5; var13 <= var3.n() + var5; var13++) {
                    for (int var14 = var3.p() - var5; var14 <= var3.p() + var5; var14++) {
                        int var15 = var13 - var3.n();
                        int var10 = var14 - var3.p();
                        if (var15 * var15 + var10 * var10 <= var5 * var5 + 1) {
                            var1.d(new cw(var13, var11, var14), ajz.Z, 0, 2);
                        }
                    }
                }
            }

            wy var12 = new wy(var1);
            var12.b(var3.n() + 0.5F, var3.o() + var4, var3.p() + 0.5F, var2.nextFloat() * 360.0F, 0.0F);
            var1.d(var12);
            var1.d(var3.b(var4), ajz.h, 0, 2);
            return true;
        } else {
            return false;
        }
    }
}

