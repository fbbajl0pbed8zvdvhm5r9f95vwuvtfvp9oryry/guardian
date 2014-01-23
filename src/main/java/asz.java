import java.util.Random;

public class asz extends asr {
    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        while (var1.d(var3) && var3.o() > 2) {
            var3 = var3.b();
        }

        if (var1.c(var3) != ajz.aE) {
            return false;
        }

        var3 = var3.b(var2.nextInt(4));
        int var4 = var2.nextInt(4) + 7;
        int var5 = var4 / 4 + var2.nextInt(2);
        if (var5 > 1 && var2.nextInt(60) == 0) {
            var3 = var3.b(10 + var2.nextInt(30));
        }

        for (int var6 = 0; var6 < var4; var6++) {
            float var7 = (1.0F - (float)var6 / var4) * var5;
            int var8 = py.f(var7);

            for (int var9 = -var8; var9 <= var8; var9++) {
                float var10 = py.a(var9) - 0.25F;

                for (int var11 = -var8; var11 <= var8; var11++) {
                    float var12 = py.a(var11) - 0.25F;
                    if ((var9 == 0 && var11 == 0 || !(var10 * var10 + var12 * var12 > var7 * var7))
                        && (var9 != -var8 && var9 != var8 && var11 != -var8 && var11 != var8 || !(var2.nextFloat() > 0.75F))) {
                        aju var13 = var1.c(var3.a(var9, var6, var11));
                        if (var13.o() == ayc.a || var13 == ajz.d || var13 == ajz.aE || var13 == ajz.aD) {
                            this.a(var1, var3.a(var9, var6, var11), ajz.cj);
                        }

                        if (var6 != 0 && var8 > 1) {
                            var13 = var1.c(var3.a(var9, -var6, var11));
                            if (var13.o() == ayc.a || var13 == ajz.d || var13 == ajz.aE || var13 == ajz.aD) {
                                this.a(var1, var3.a(var9, -var6, var11), ajz.cj);
                            }
                        }
                    }
                }
            }
        }

        int var15 = var5 - 1;
        if (var15 < 0) {
            var15 = 0;
        } else if (var15 > 1) {
            var15 = 1;
        }

        for (int var16 = -var15; var16 <= var15; var16++) {
            for (int var17 = -var15; var17 <= var15; var17++) {
                cw var18 = new cw(var3.n() + var16, -1, var3.p() + var17);
                int var19 = 50;
                if (Math.abs(var16) == 1 && Math.abs(var17) == 1) {
                    var19 = var2.nextInt(5);
                }

                while (var18.o() > 50) {
                    aju var20 = var1.c(var18);
                    if (var20.o() != ayc.a && var20 != ajz.d && var20 != ajz.aE && var20 != ajz.aD && var20 != ajz.cj) {
                        break;
                    }

                    this.a(var1, var18, ajz.cj);
                    var18 = var18.b();
                    if (--var19 <= 0) {
                        var18 = var18.c(var2.nextInt(5) + 1);
                        var19 = var2.nextInt(5);
                    }
                }
            }
        }

        return true;
    }
}

