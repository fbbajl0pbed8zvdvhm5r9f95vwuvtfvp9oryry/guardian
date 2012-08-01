package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.noise.PerlinNoiseGenerator;

public class NoiseGenerator extends AbstractNoiseGenerator {
    private PerlinNoiseGenerator[] field_110;
    private int field_111;

    public NoiseGenerator(Random var1, int var2) {
        this.field_111 = var2;
        this.field_110 = new PerlinNoiseGenerator[var2];

        for (int var3 = 0; var3 < var2; var3++) {
            this.field_110[var3] = new PerlinNoiseGenerator(var1);
        }
    }

    public double[] method_122(double[] var1, int var2, int var3, int var4, int var5, int var6, int var7, double var8, double var10, double var12) {
        if (var1 == null) {
            var1 = new double[var5 * var6 * var7];
        } else {
            for (int var14 = 0; var14 < var1.length; var14++) {
                var1[var14] = 0.0;
            }
        }

        double var27 = 1.0;

        for (int var16 = 0; var16 < this.field_111; var16++) {
            double var17 = var2 * var27 * var8;
            double var19 = var3 * var27 * var10;
            double var21 = var4 * var27 * var12;
            long var23 = MathHelper.lfloor(var17);
            long var25 = MathHelper.lfloor(var21);
            var17 -= var23;
            var21 -= var25;
            var23 %= 16777216L;
            var25 %= 16777216L;
            var17 += var23;
            var21 += var25;
            this.field_110[var16].method_119(var1, var17, var19, var21, var5, var6, var7, var8 * var27, var10 * var27, var12 * var27, var27);
            var27 /= 2.0;
        }

        return var1;
    }

    public double[] method_121(double[] var1, int var2, int var3, int var4, int var5, double var6, double var8, double var10) {
        return this.method_122(var1, var2, 10, var3, var4, 1, var5, var6, 1.0, var8);
    }
}

