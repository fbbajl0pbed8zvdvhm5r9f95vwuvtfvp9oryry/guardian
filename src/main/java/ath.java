import java.util.Random;

public class ath extends asr {
    private final aju a;
    private final int b;
    private final int c;
    private final aju d;

    public ath(aju var1, int var2) {
        this(var1, 0, var2, ajz.b);
    }

    public ath(aju var1, int var2, int var3) {
        this(var1, var2, var3, ajz.b);
    }

    public ath(aju var1, int var2, aju var3) {
        this(var1, 0, var2, var3);
    }

    public ath(aju var1, int var2, int var3, aju var4) {
        this.a = var1;
        this.b = var2;
        this.c = var3;
        this.d = var4;
    }

    @Override
    public boolean a(ahn var1, Random var2, cw var3) {
        float var4 = var2.nextFloat() * (float) Math.PI;
        double var5 = var3.n() + 8 + py.a(var4) * this.c / 8.0F;
        double var7 = var3.n() + 8 - py.a(var4) * this.c / 8.0F;
        double var9 = var3.p() + 8 + py.b(var4) * this.c / 8.0F;
        double var11 = var3.p() + 8 - py.b(var4) * this.c / 8.0F;
        double var13 = var3.o() + var2.nextInt(3) - 2;
        double var15 = var3.o() + var2.nextInt(3) - 2;

        for (int var17 = 0; var17 <= this.c; var17++) {
            double var18 = var5 + (var7 - var5) * var17 / this.c;
            double var20 = var13 + (var15 - var13) * var17 / this.c;
            double var22 = var9 + (var11 - var9) * var17 / this.c;
            double var24 = var2.nextDouble() * this.c / 16.0;
            double var26 = (py.a(var17 * (float) Math.PI / this.c) + 1.0F) * var24 + 1.0;
            double var28 = (py.a(var17 * (float) Math.PI / this.c) + 1.0F) * var24 + 1.0;
            int var30 = py.c(var18 - var26 / 2.0);
            int var31 = py.c(var20 - var28 / 2.0);
            int var32 = py.c(var22 - var26 / 2.0);
            int var33 = py.c(var18 + var26 / 2.0);
            int var34 = py.c(var20 + var28 / 2.0);
            int var35 = py.c(var22 + var26 / 2.0);

            for (int var36 = var30; var36 <= var33; var36++) {
                double var37 = (var36 + 0.5 - var18) / (var26 / 2.0);
                if (var37 * var37 < 1.0) {
                    for (int var39 = var31; var39 <= var34; var39++) {
                        double var40 = (var39 + 0.5 - var20) / (var28 / 2.0);
                        if (var37 * var37 + var40 * var40 < 1.0) {
                            for (int var42 = var32; var42 <= var35; var42++) {
                                double var43 = (var42 + 0.5 - var22) / (var26 / 2.0);
                                if (var37 * var37 + var40 * var40 + var43 * var43 < 1.0) {
                                    cw var45 = new cw(var36, var39, var42);
                                    if (var1.c(var45) == this.d) {
                                        var1.d(var45, this.a, this.b, 2);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return true;
    }
}

