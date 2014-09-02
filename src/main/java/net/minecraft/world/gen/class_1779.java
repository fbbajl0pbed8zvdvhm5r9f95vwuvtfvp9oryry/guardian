package net.minecraft.world.gen;

import java.util.Random;

public class class_1779 extends AbstractNoiseGenerator {
    private int[] field_7551 = new int[512];
    public double field_7548;
    public double field_7549;
    public double field_7550;
    private static final double[] field_7552 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] field_7553 = new double[]{1.0, 1.0, -1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0};
    private static final double[] field_7554 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};
    private static final double[] field_7555 = new double[]{1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 1.0, -1.0, 0.0, 0.0, 0.0, 0.0, 1.0, 0.0, -1.0, 0.0};
    private static final double[] field_7556 = new double[]{0.0, 0.0, 0.0, 0.0, 1.0, 1.0, -1.0, -1.0, 1.0, 1.0, -1.0, -1.0, 0.0, 1.0, 0.0, -1.0};

    public class_1779() {
        this(new Random());
    }

    public class_1779(Random var1) {
        this.field_7548 = var1.nextDouble() * 256.0;
        this.field_7549 = var1.nextDouble() * 256.0;
        this.field_7550 = var1.nextDouble() * 256.0;
        int var2 = 0;

        while (var2 < 256) {
            this.field_7551[var2] = var2++;
        }

        for (int var5 = 0; var5 < 256; var5++) {
            int var3 = var1.nextInt(256 - var5) + var5;
            int var4 = this.field_7551[var5];
            this.field_7551[var5] = this.field_7551[var3];
            this.field_7551[var3] = var4;
            this.field_7551[var5 + 256] = this.field_7551[var5];
        }
    }

    public final double method_6578(double var1, double var3, double var5) {
        return var3 + var1 * (var5 - var3);
    }

    public final double method_6575(int var1, double var2, double var4) {
        int var6 = var1 & 15;
        return field_7555[var6] * var2 + field_7556[var6] * var4;
    }

    public final double method_6576(int var1, double var2, double var4, double var6) {
        int var8 = var1 & 15;
        return field_7552[var8] * var2 + field_7553[var8] * var4 + field_7554[var8] * var6;
    }

    public void method_6577(
        double[] var1, double var2, double var4, double var6, int var8, int var9, int var10, double var11, double var13, double var15, double var17
    ) {
        if (var9 == 1) {
            int var64 = 0;
            int var66 = 0;
            int var21 = 0;
            int var69 = 0;
            double var72 = 0.0;
            double var76 = 0.0;
            int var80 = 0;
            double var82 = 1.0 / var17;

            for (int var30 = 0; var30 < var8; var30++) {
                double var83 = var2 + var30 * var11 + this.field_7548;
                int var85 = (int)var83;
                if (var83 < var85) {
                    var85--;
                }

                int var34 = var85 & 0xFF;
                var83 -= var85;
                double var86 = var83 * var83 * var83 * (var83 * (var83 * 6.0 - 15.0) + 10.0);

                for (int var87 = 0; var87 < var10; var87++) {
                    double var89 = var6 + var87 * var15 + this.field_7550;
                    int var91 = (int)var89;
                    if (var89 < var91) {
                        var91--;
                    }

                    int var92 = var91 & 0xFF;
                    var89 -= var91;
                    double var93 = var89 * var89 * var89 * (var89 * (var89 * 6.0 - 15.0) + 10.0);
                    var64 = this.field_7551[var34] + 0;
                    var66 = this.field_7551[var64] + var92;
                    var21 = this.field_7551[var34 + 1] + 0;
                    var69 = this.field_7551[var21] + var92;
                    var72 = this.method_6578(
                        var86, this.method_6575(this.field_7551[var66], var83, var89), this.method_6576(this.field_7551[var69], var83 - 1.0, 0.0, var89)
                    );
                    var76 = this.method_6578(
                        var86,
                        this.method_6576(this.field_7551[var66 + 1], var83, 0.0, var89 - 1.0),
                        this.method_6576(this.field_7551[var69 + 1], var83 - 1.0, 0.0, var89 - 1.0)
                    );
                    double var94 = this.method_6578(var93, var72, var76);
                    var1[var80++] += var94 * var82;
                }
            }
        } else {
            int var19 = 0;
            double var20 = 1.0 / var17;
            int var22 = -1;
            int var23 = 0;
            int var24 = 0;
            int var25 = 0;
            int var26 = 0;
            int var27 = 0;
            int var28 = 0;
            double var29 = 0.0;
            double var31 = 0.0;
            double var33 = 0.0;
            double var35 = 0.0;

            for (int var37 = 0; var37 < var8; var37++) {
                double var38 = var2 + var37 * var11 + this.field_7548;
                int var40 = (int)var38;
                if (var38 < var40) {
                    var40--;
                }

                int var41 = var40 & 0xFF;
                var38 -= var40;
                double var42 = var38 * var38 * var38 * (var38 * (var38 * 6.0 - 15.0) + 10.0);

                for (int var44 = 0; var44 < var10; var44++) {
                    double var45 = var6 + var44 * var15 + this.field_7550;
                    int var47 = (int)var45;
                    if (var45 < var47) {
                        var47--;
                    }

                    int var48 = var47 & 0xFF;
                    var45 -= var47;
                    double var49 = var45 * var45 * var45 * (var45 * (var45 * 6.0 - 15.0) + 10.0);

                    for (int var51 = 0; var51 < var9; var51++) {
                        double var52 = var4 + var51 * var13 + this.field_7549;
                        int var54 = (int)var52;
                        if (var52 < var54) {
                            var54--;
                        }

                        int var55 = var54 & 0xFF;
                        var52 -= var54;
                        double var56 = var52 * var52 * var52 * (var52 * (var52 * 6.0 - 15.0) + 10.0);
                        if (var51 == 0 || var55 != var22) {
                            var22 = var55;
                            var23 = this.field_7551[var41] + var55;
                            var24 = this.field_7551[var23] + var48;
                            var25 = this.field_7551[var23 + 1] + var48;
                            var26 = this.field_7551[var41 + 1] + var55;
                            var27 = this.field_7551[var26] + var48;
                            var28 = this.field_7551[var26 + 1] + var48;
                            var29 = this.method_6578(
                                var42,
                                this.method_6576(this.field_7551[var24], var38, var52, var45),
                                this.method_6576(this.field_7551[var27], var38 - 1.0, var52, var45)
                            );
                            var31 = this.method_6578(
                                var42,
                                this.method_6576(this.field_7551[var25], var38, var52 - 1.0, var45),
                                this.method_6576(this.field_7551[var28], var38 - 1.0, var52 - 1.0, var45)
                            );
                            var33 = this.method_6578(
                                var42,
                                this.method_6576(this.field_7551[var24 + 1], var38, var52, var45 - 1.0),
                                this.method_6576(this.field_7551[var27 + 1], var38 - 1.0, var52, var45 - 1.0)
                            );
                            var35 = this.method_6578(
                                var42,
                                this.method_6576(this.field_7551[var25 + 1], var38, var52 - 1.0, var45 - 1.0),
                                this.method_6576(this.field_7551[var28 + 1], var38 - 1.0, var52 - 1.0, var45 - 1.0)
                            );
                        }

                        double var58 = this.method_6578(var56, var29, var31);
                        double var60 = this.method_6578(var56, var33, var35);
                        double var62 = this.method_6578(var49, var58, var60);
                        var1[var19++] += var62 * var20;
                    }
                }
            }
        }
    }
}

