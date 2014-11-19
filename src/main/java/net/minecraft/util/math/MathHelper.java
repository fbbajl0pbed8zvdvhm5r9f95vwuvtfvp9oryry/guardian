package net.minecraft.util.math;

import java.util.Random;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class MathHelper {
    public static final float SQUARE_ROOT_OF_TWO = sqrt(2.0F);
    private static final float[] SINE_TABLE = new float[65536];
    private static final int[] MULTIPLY_DE_BRUIJN_BIT_POSITION;
    private static final double SMALLEST_FRACTION_FREE_DOUBLE;
    private static final double[] ARCSINE_TABLE;
    private static final double[] COSINE_TABLE;

    public static float sin(float var0) {
        return SINE_TABLE[(int)(var0 * 10430.378F) & 65535];
    }

    public static float cos(float var0) {
        return SINE_TABLE[(int)(var0 * 10430.378F + 16384.0F) & 65535];
    }

    public static float sqrt(float var0) {
        return (float)Math.sqrt(var0);
    }

    public static float sqrt(double var0) {
        return (float)Math.sqrt(var0);
    }

    public static int floor(float var0) {
        int var1 = (int)var0;
        return var0 < var1 ? var1 - 1 : var1;
    }

    @Environment(EnvType.CLIENT)
    public static int fastFloor(double var0) {
        return (int)(var0 + 1024.0) - 1024;
    }

    public static int floor(double var0) {
        int var2 = (int)var0;
        return var0 < var2 ? var2 - 1 : var2;
    }

    public static long lfloor(double var0) {
        long var2 = (long)var0;
        return var0 < var2 ? var2 - 1L : var2;
    }

    @Environment(EnvType.CLIENT)
    public static int absFloor(double var0) {
        return (int)(var0 >= 0.0 ? var0 : -var0 + 1.0);
    }

    public static float abs(float var0) {
        return var0 >= 0.0F ? var0 : -var0;
    }

    public static int abs(int var0) {
        return var0 >= 0 ? var0 : -var0;
    }

    public static int ceil(float var0) {
        int var1 = (int)var0;
        return var0 > var1 ? var1 + 1 : var1;
    }

    public static int ceil(double var0) {
        int var2 = (int)var0;
        return var0 > var2 ? var2 + 1 : var2;
    }

    public static int clamp(int var0, int var1, int var2) {
        if (var0 < var1) {
            return var1;
        } else {
            return var0 > var2 ? var2 : var0;
        }
    }

    public static float clamp(float var0, float var1, float var2) {
        if (var0 < var1) {
            return var1;
        } else {
            return var0 > var2 ? var2 : var0;
        }
    }

    public static double clamp(double var0, double var2, double var4) {
        if (var0 < var2) {
            return var2;
        } else {
            return var0 > var4 ? var4 : var0;
        }
    }

    public static double clampedLerp(double var0, double var2, double var4) {
        if (var4 < 0.0) {
            return var0;
        } else {
            return var4 > 1.0 ? var2 : var0 + (var2 - var0) * var4;
        }
    }

    public static double absMax(double var0, double var2) {
        if (var0 < 0.0) {
            var0 = -var0;
        }

        if (var2 < 0.0) {
            var2 = -var2;
        }

        return var0 > var2 ? var0 : var2;
    }

    public static int nextInt(Random var0, int var1, int var2) {
        return var1 >= var2 ? var1 : var0.nextInt(var2 - var1 + 1) + var1;
    }

    @Environment(EnvType.CLIENT)
    public static int floorDiv(int var0, int var1) {
        return var0 < 0 ? -((-var0 - 1) / var1) - 1 : var0 / var1;
    }

    public static float nextFloat(Random var0, float var1, float var2) {
        return var1 >= var2 ? var1 : var0.nextFloat() * (var2 - var1) + var1;
    }

    public static double nextDouble(Random var0, double var1, double var3) {
        return var1 >= var3 ? var1 : var0.nextDouble() * (var3 - var1) + var1;
    }

    public static double average(long[] var0) {
        long var1 = 0L;

        for (long var6 : var0) {
            var1 += var6;
        }

        return (double)var1 / var0.length;
    }

    public static float wrapDegrees(float var0) {
        var0 %= 360.0F;
        if (var0 >= 180.0F) {
            var0 -= 360.0F;
        }

        if (var0 < -180.0F) {
            var0 += 360.0F;
        }

        return var0;
    }

    @Environment(EnvType.CLIENT)
    public static boolean approximatelyEquals(float var0, float var1) {
        return abs(var1 - var0) < 1.0E-5F;
    }

    @Environment(EnvType.CLIENT)
    public static int floorMod(int var0, int var1) {
        return (var0 % var1 + var1) % var1;
    }

    public static double wrapDegrees(double var0) {
        var0 %= 360.0;
        if (var0 >= 180.0) {
            var0 -= 360.0;
        }

        if (var0 < -180.0) {
            var0 += 360.0;
        }

        return var0;
    }

    public static int parseInt(String var0, int var1) {
        try {
            return Integer.parseInt(var0);
        } catch (Throwable var3) {
            return var1;
        }
    }

    public static int parseInt(String var0, int var1, int var2) {
        return Math.max(var2, parseInt(var0, var1));
    }

    public static double parseDouble(String var0, double var1) {
        try {
            return Double.parseDouble(var0);
        } catch (Throwable var4) {
            return var1;
        }
    }

    public static double parseDouble(String var0, double var1, double var3) {
        return Math.max(var3, parseDouble(var0, var1));
    }

    public static int smallestEncompassingPowerOfTwo(int var0) {
        int var1 = var0 - 1;
        var1 |= var1 >> 1;
        var1 |= var1 >> 2;
        var1 |= var1 >> 4;
        var1 |= var1 >> 8;
        var1 |= var1 >> 16;
        return var1 + 1;
    }

    private static boolean isPowerOfTwo(int var0) {
        return var0 != 0 && (var0 & var0 - 1) == 0;
    }

    private static int log2DeBruijn(int var0) {
        var0 = isPowerOfTwo(var0) ? var0 : smallestEncompassingPowerOfTwo(var0);
        return MULTIPLY_DE_BRUIJN_BIT_POSITION[(int)(var0 * 125613361L >> 27) & 31];
    }

    public static int log2(int var0) {
        return log2DeBruijn(var0) - (isPowerOfTwo(var0) ? 0 : 1);
    }

    public static int roundUp(int var0, int var1) {
        if (var1 == 0) {
            return 0;
        }

        if (var0 == 0) {
            return var1;
        }

        if (var0 < 0) {
            var1 *= -1;
        }

        int var2 = var0 % var1;
        return var2 == 0 ? var0 : var0 + var1 - var2;
    }

    @Environment(EnvType.CLIENT)
    public static int packRgb(float var0, float var1, float var2) {
        return packRgb(floor(var0 * 255.0F), floor(var1 * 255.0F), floor(var2 * 255.0F));
    }

    @Environment(EnvType.CLIENT)
    public static int packRgb(int var0, int var1, int var2) {
        int var3 = var0;
        var3 = (var3 << 8) + var1;
        return (var3 << 8) + var2;
    }

    @Environment(EnvType.CLIENT)
    public static int multiplyColors(int var0, int var1) {
        int var2 = (var0 & 0xFF0000) >> 16;
        int var3 = (var1 & 0xFF0000) >> 16;
        int var4 = (var0 & 0xFF00) >> 8;
        int var5 = (var1 & 0xFF00) >> 8;
        int var6 = (var0 & 0xFF) >> 0;
        int var7 = (var1 & 0xFF) >> 0;
        int var8 = (int)((float)var2 * var3 / 255.0F);
        int var9 = (int)((float)var4 * var5 / 255.0F);
        int var10 = (int)((float)var6 * var7 / 255.0F);
        return var0 & 0xFF000000 | var8 << 16 | var9 << 8 | var10;
    }

    @Environment(EnvType.CLIENT)
    public static double fractionalPart(double var0) {
        return var0 - Math.floor(var0);
    }

    @Environment(EnvType.CLIENT)
    public static long hashCode(Vec3i var0) {
        return hashCode(var0.getX(), var0.getY(), var0.getZ());
    }

    @Environment(EnvType.CLIENT)
    public static long hashCode(int var0, int var1, int var2) {
        long var3 = var0 * 3129871 ^ var2 * 116129781L ^ var1;
        return var3 * var3 * 42317861L + var3 * 11L;
    }

    public static UUID randomUuid(Random var0) {
        long var1 = var0.nextLong() & -61441L | 16384L;
        long var3 = var0.nextLong() & 4611686018427387903L | Long.MIN_VALUE;
        return new UUID(var1, var3);
    }

    public static double minusDiv(double var0, double var2, double var4) {
        return (var0 - var2) / (var4 - var2);
    }

    public static double atan2(double var0, double var2) {
        double var4 = var2 * var2 + var0 * var0;
        if (Double.isNaN(var4)) {
            return Double.NaN;
        }

        boolean var6 = var0 < 0.0;
        if (var6) {
            var0 = -var0;
        }

        boolean var7 = var2 < 0.0;
        if (var7) {
            var2 = -var2;
        }

        boolean var8 = var0 > var2;
        if (var8) {
            double var9 = var2;
            var2 = var0;
            var0 = var9;
        }

        double var28 = fastInverseSqrt(var4);
        var2 *= var28;
        var0 *= var28;
        double var11 = SMALLEST_FRACTION_FREE_DOUBLE + var0;
        int var13 = (int)Double.doubleToRawLongBits(var11);
        double var14 = ARCSINE_TABLE[var13];
        double var16 = COSINE_TABLE[var13];
        double var18 = var11 - SMALLEST_FRACTION_FREE_DOUBLE;
        double var20 = var0 * var16 - var2 * var18;
        double var22 = (6.0 + var20 * var20) * var20 * 0.16666666666666666;
        double var24 = var14 + var22;
        if (var8) {
            var24 = (Math.PI / 2) - var24;
        }

        if (var7) {
            var24 = Math.PI - var24;
        }

        if (var6) {
            var24 = -var24;
        }

        return var24;
    }

    public static double fastInverseSqrt(double var0) {
        double var2 = 0.5 * var0;
        long var4 = Double.doubleToRawLongBits(var0);
        var4 = 6910469410427058090L - (var4 >> 1);
        var0 = Double.longBitsToDouble(var4);
        return var0 * (1.5 - var2 * var0 * var0);
    }

    static {
        for (int var0 = 0; var0 < 65536; var0++) {
            SINE_TABLE[var0] = (float)Math.sin(var0 * Math.PI * 2.0 / 65536.0);
        }

        MULTIPLY_DE_BRUIJN_BIT_POSITION = new int[]{
            0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
        };
        SMALLEST_FRACTION_FREE_DOUBLE = Double.longBitsToDouble(4805340802404319232L);
        ARCSINE_TABLE = new double[257];
        COSINE_TABLE = new double[257];

        for (int var5 = 0; var5 < 257; var5++) {
            double var1 = var5 / 256.0;
            double var3 = Math.asin(var1);
            COSINE_TABLE[var5] = Math.cos(var3);
            ARCSINE_TABLE[var5] = var3;
        }
    }
}

