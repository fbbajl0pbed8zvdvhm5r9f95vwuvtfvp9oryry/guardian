package net.minecraft.util.math.noise;

import java.util.Random;

public class NoiseSampler {
    private static int[][] field_7564 = new int[][]{
        {1, 1, 0}, {-1, 1, 0}, {1, -1, 0}, {-1, -1, 0}, {1, 0, 1}, {-1, 0, 1}, {1, 0, -1}, {-1, 0, -1}, {0, 1, 1}, {0, -1, 1}, {0, 1, -1}, {0, -1, -1}
    };
    public static final double SQRT3 = Math.sqrt(3.0);
    private int[] permutations = new int[512];
    public double field_7561;
    public double field_7562;
    public double field_7563;
    private static final double field_7566 = 0.5 * (SQRT3 - 1.0);
    private static final double field_7567 = (3.0 - SQRT3) / 6.0;

    public NoiseSampler() {
        this(new Random());
    }

    public NoiseSampler(Random var1) {
        this.field_7561 = var1.nextDouble() * 256.0;
        this.field_7562 = var1.nextDouble() * 256.0;
        this.field_7563 = var1.nextDouble() * 256.0;
        int var2 = 0;

        while (var2 < 256) {
            this.permutations[var2] = var2++;
        }

        for (int var5 = 0; var5 < 256; var5++) {
            int var3 = var1.nextInt(256 - var5) + var5;
            int var4 = this.permutations[var5];
            this.permutations[var5] = this.permutations[var3];
            this.permutations[var3] = var4;
            this.permutations[var5 + 256] = this.permutations[var5];
        }
    }

    private static int method_6582(double var0) {
        return var0 > 0.0 ? (int)var0 : (int)var0 - 1;
    }

    private static double method_6585(int[] var0, double var1, double var3) {
        return var0[0] * var1 + var0[1] * var3;
    }

    public double sample(double var1, double var3) {
        double var11 = 0.5 * (SQRT3 - 1.0);
        double var13 = (var1 + var3) * var11;
        int var15 = method_6582(var1 + var13);
        int var16 = method_6582(var3 + var13);
        double var17 = (3.0 - SQRT3) / 6.0;
        double var19 = (var15 + var16) * var17;
        double var21 = var15 - var19;
        double var23 = var16 - var19;
        double var25 = var1 - var21;
        double var27 = var3 - var23;
        byte var29;
        byte var30;
        if (var25 > var27) {
            var29 = 1;
            var30 = 0;
        } else {
            var29 = 0;
            var30 = 1;
        }

        double var31 = var25 - var29 + var17;
        double var33 = var27 - var30 + var17;
        double var35 = var25 - 1.0 + 2.0 * var17;
        double var37 = var27 - 1.0 + 2.0 * var17;
        int var39 = var15 & 0xFF;
        int var40 = var16 & 0xFF;
        int var41 = this.permutations[var39 + this.permutations[var40]] % 12;
        int var42 = this.permutations[var39 + var29 + this.permutations[var40 + var30]] % 12;
        int var43 = this.permutations[var39 + 1 + this.permutations[var40 + 1]] % 12;
        double var44 = 0.5 - var25 * var25 - var27 * var27;
        double var5;
        if (var44 < 0.0) {
            var5 = 0.0;
        } else {
            var44 *= var44;
            var5 = var44 * var44 * method_6585(field_7564[var41], var25, var27);
        }

        double var46 = 0.5 - var31 * var31 - var33 * var33;
        double var7;
        if (var46 < 0.0) {
            var7 = 0.0;
        } else {
            var46 *= var46;
            var7 = var46 * var46 * method_6585(field_7564[var42], var31, var33);
        }

        double var48 = 0.5 - var35 * var35 - var37 * var37;
        double var9;
        if (var48 < 0.0) {
            var9 = 0.0;
        } else {
            var48 *= var48;
            var9 = var48 * var48 * method_6585(field_7564[var43], var35, var37);
        }

        return 70.0 * (var5 + var7 + var9);
    }

    public void method_6584(double[] var1, double var2, double var4, int var6, int var7, double var8, double var10, double var12) {
        int var14 = 0;

        for (int var15 = 0; var15 < var7; var15++) {
            double var16 = (var4 + var15) * var10 + this.field_7562;

            for (int var18 = 0; var18 < var6; var18++) {
                double var19 = (var2 + var18) * var8 + this.field_7561;
                double var27 = (var19 + var16) * field_7566;
                int var29 = method_6582(var19 + var27);
                int var30 = method_6582(var16 + var27);
                double var31 = (var29 + var30) * field_7567;
                double var33 = var29 - var31;
                double var35 = var30 - var31;
                double var37 = var19 - var33;
                double var39 = var16 - var35;
                byte var41;
                byte var42;
                if (var37 > var39) {
                    var41 = 1;
                    var42 = 0;
                } else {
                    var41 = 0;
                    var42 = 1;
                }

                double var43 = var37 - var41 + field_7567;
                double var45 = var39 - var42 + field_7567;
                double var47 = var37 - 1.0 + 2.0 * field_7567;
                double var49 = var39 - 1.0 + 2.0 * field_7567;
                int var51 = var29 & 0xFF;
                int var52 = var30 & 0xFF;
                int var53 = this.permutations[var51 + this.permutations[var52]] % 12;
                int var54 = this.permutations[var51 + var41 + this.permutations[var52 + var42]] % 12;
                int var55 = this.permutations[var51 + 1 + this.permutations[var52 + 1]] % 12;
                double var56 = 0.5 - var37 * var37 - var39 * var39;
                double var21;
                if (var56 < 0.0) {
                    var21 = 0.0;
                } else {
                    var56 *= var56;
                    var21 = var56 * var56 * method_6585(field_7564[var53], var37, var39);
                }

                double var58 = 0.5 - var43 * var43 - var45 * var45;
                double var23;
                if (var58 < 0.0) {
                    var23 = 0.0;
                } else {
                    var58 *= var58;
                    var23 = var58 * var58 * method_6585(field_7564[var54], var43, var45);
                }

                double var60 = 0.5 - var47 * var47 - var49 * var49;
                double var25;
                if (var60 < 0.0) {
                    var25 = 0.0;
                } else {
                    var60 *= var60;
                    var25 = var60 * var60 * method_6585(field_7564[var55], var47, var49);
                }

                var1[var14++] += 70.0 * (var21 + var23 + var25) * var12;
            }
        }
    }
}

