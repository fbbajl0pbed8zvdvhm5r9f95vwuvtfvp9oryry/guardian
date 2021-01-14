package net.minecraft.util;

import java.util.Random;
import java.util.UUID;
import java.util.function.IntPredicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.Util;
import net.minecraft.core.Vec3i;
import org.apache.commons.lang3.math.NumberUtils;

public class Mth {
    public static final float SQRT_OF_TWO = sqrt(2.0F);
    private static final float[] SIN = Util.make(new float[65536], fs -> {
        for (int ix = 0; ix < fs.length; ix++) {
            fs[ix] = (float)Math.sin(ix * Math.PI * 2.0 / 65536.0);
        }
    });
    private static final Random RANDOM = new Random();
    /**
     * Though it looks like an array, this is really more like a mapping. Key (index of this array) is the upper 5 bits of the result of multiplying a 32-bit unsigned integer by the B(2, 5) De Bruijn sequence 0x077CB531. Value (value stored in the array) is the unique index (from the right) of the leftmo
     */
    private static final int[] MULTIPLY_DE_BRUIJN_BIT_POSITION = new int[]{
        0, 1, 28, 2, 29, 14, 24, 3, 30, 22, 20, 15, 25, 17, 4, 8, 31, 27, 13, 23, 21, 19, 16, 7, 26, 12, 18, 6, 11, 5, 10, 9
    };
    private static final double FRAC_BIAS = Double.longBitsToDouble(4805340802404319232L);
    private static final double[] ASIN_TAB = new double[257];
    private static final double[] COS_TAB = new double[257];

    /**
     * sin looked up in a table
     */
    public static float sin(float value) {
        return SIN[(int)(value * 10430.378F) & 65535];
    }

    /**
     * cos looked up in the sin table with the appropriate offset
     */
    public static float cos(float value) {
        return SIN[(int)(value * 10430.378F + 16384.0F) & 65535];
    }

    public static float sqrt(float value) {
        return (float)Math.sqrt(value);
    }

    public static float sqrt(double d) {
        return (float)Math.sqrt(d);
    }

    /**
     * Returns the greatest integer less than or equal to the float argument
     */
    public static int floor(float value) {
        int i = (int)value;
        return value < i ? i - 1 : i;
    }

    /**
     * returns par0 cast as an int, and no greater than Integer.MAX_VALUE-1024
     */
    @Environment(EnvType.CLIENT)
    public static int fastFloor(double value) {
        return (int)(value + 1024.0) - 1024;
    }

    /**
     * Returns the greatest integer less than or equal to the double argument
     */
    public static int floor(double value) {
        int i = (int)value;
        return value < i ? i - 1 : i;
    }

    /**
     * Long version of floor()
     */
    public static long lfloor(double value) {
        long l = (long)value;
        return value < l ? l - 1L : l;
    }

    public static float abs(float value) {
        return Math.abs(value);
    }

    /**
     * Returns the unsigned value of an int.
     */
    public static int abs(int value) {
        return Math.abs(value);
    }

    public static int ceil(float value) {
        int i = (int)value;
        return value > i ? i + 1 : i;
    }

    public static int ceil(double value) {
        int i = (int)value;
        return value > i ? i + 1 : i;
    }

    /**
     * Returns the given value if between the lower and the upper bound. If the value is less than the lower bound, returns the lower bound. If the value is greater than the upper bound, returns the upper bound.
     * 
     * @param value The value that is clamped.
     * @param min The lower bound for the clamp.
     * @param max The upper bound for the clamp.
     */
    public static int clamp(int value, int min, int max) {
        if (value < min) {
            return min;
        } else {
            return value > max ? max : value;
        }
    }

    /**
     * Returns the given value if between the lower and the upper bound. If the value is less than the lower bound, returns the lower bound. If the value is greater than the upper bound, returns the upper bound.
     * 
     * @param value The value that is clamped.
     * @param min The lower bound for the clamp.
     * @param max The upper bound for the clamp.
     */
    public static float clamp(float value, float min, float max) {
        if (value < min) {
            return min;
        } else {
            return value > max ? max : value;
        }
    }

    /**
     * Returns the given value if between the lower and the upper bound. If the value is less than the lower bound, returns the lower bound. If the value is greater than the upper bound, returns the upper bound.
     * 
     * @param value The value that is clamped.
     * @param min The lower bound for the clamp.
     * @param max The upper bound for the clamp.
     */
    @Environment(EnvType.CLIENT)
    public static long clamp(long value, long min, long max) {
        if (value < min) {
            return min;
        } else {
            return value > max ? max : value;
        }
    }

    /**
     * Returns the given value if between the lower and the upper bound. If the value is less than the lower bound, returns the lower bound. If the value is greater than the upper bound, returns the upper bound.
     * 
     * @param value The value that is clamped.
     * @param min The lower bound for the clamp.
     * @param max The upper bound for the clamp.
     */
    public static double clamp(double value, double min, double max) {
        if (value < min) {
            return min;
        } else {
            return value > max ? max : value;
        }
    }

    /**
     * Method for linear interpolation of doubles.
     * 
     * @param start Start value for the lerp.
     * @param end End value for the lerp.
     * @param delta A value between 0 and 1 that indicates the percentage of the lerp. (0 will give the start value and 1 will give the end value) If the value is not between 0 and 1, it is clamped.
     */
    public static double clampedLerp(double start, double end, double delta) {
        if (delta < 0.0) {
            return start;
        } else {
            return delta > 1.0 ? end : lerp(delta, start, end);
        }
    }

    /**
     * Maximum of the absolute value of two numbers.
     */
    public static double absMax(double x, double y) {
        if (x < 0.0) {
            x = -x;
        }

        if (y < 0.0) {
            y = -y;
        }

        return x > y ? x : y;
    }

    /**
     * Buckets an integer with specifed bucket sizes.
     */
    public static int intFloorDiv(int x, int y) {
        return Math.floorDiv(x, y);
    }

    public static int nextInt(Random random, int minimum, int maximum) {
        return minimum >= maximum ? minimum : random.nextInt(maximum - minimum + 1) + minimum;
    }

    public static float nextFloat(Random random, float minimum, float maximum) {
        return minimum >= maximum ? minimum : random.nextFloat() * (maximum - minimum) + minimum;
    }

    public static double nextDouble(Random random, double minimum, double maximum) {
        return minimum >= maximum ? minimum : random.nextDouble() * (maximum - minimum) + minimum;
    }

    public static double average(long[] values) {
        long l = 0L;

        for (long m : values) {
            l += m;
        }

        return (double)l / values.length;
    }

    @Environment(EnvType.CLIENT)
    public static boolean equal(float x, float y) {
        return Math.abs(y - x) < 1.0E-5F;
    }

    public static boolean equal(double x, double y) {
        return Math.abs(y - x) < 1.0E-5F;
    }

    public static int positiveModulo(int x, int y) {
        return Math.floorMod(x, y);
    }

    @Environment(EnvType.CLIENT)
    public static float positiveModulo(float numerator, float denominator) {
        return (numerator % denominator + denominator) % denominator;
    }

    @Environment(EnvType.CLIENT)
    public static double positiveModulo(double numerator, double denominator) {
        return (numerator % denominator + denominator) % denominator;
    }

    /**
     * Adjust the angle so that his value is in range [-180180[
     */
    @Environment(EnvType.CLIENT)
    public static int wrapDegrees(int angle) {
        int i = angle % 360;
        if (i >= 180) {
            i -= 360;
        }

        if (i < -180) {
            i += 360;
        }

        return i;
    }

    /**
     * the angle is reduced to an angle between -180 and +180 by mod, and a 360 check
     */
    public static float wrapDegrees(float value) {
        float f = value % 360.0F;
        if (f >= 180.0F) {
            f -= 360.0F;
        }

        if (f < -180.0F) {
            f += 360.0F;
        }

        return f;
    }

    /**
     * the angle is reduced to an angle between -180 and +180 by mod, and a 360 check
     */
    public static double wrapDegrees(double value) {
        double d = value % 360.0;
        if (d >= 180.0) {
            d -= 360.0;
        }

        if (d < -180.0) {
            d += 360.0;
        }

        return d;
    }

    public static float degreesDifference(float f, float g) {
        return wrapDegrees(g - f);
    }

    public static float degreesDifferenceAbs(float f, float g) {
        return abs(degreesDifference(f, g));
    }

    public static float rotateIfNecessary(float f, float g, float h) {
        float i = degreesDifference(f, g);
        float j = clamp(i, -h, h);
        return g - j;
    }

    public static float approach(float f, float g, float h) {
        h = abs(h);
        return f < g ? clamp(f + h, f, g) : clamp(f - h, g, f);
    }

    public static float approachDegrees(float f, float g, float h) {
        float i = degreesDifference(f, g);
        return approach(f, f + i, h);
    }

    /**
     * Returns the input value rounded up to the next highest power of two.
     */
    public static int smallestEncompassingPowerOfTwo(int value) {
        int i = value - 1;
        i |= i >> 1;
        i |= i >> 2;
        i |= i >> 4;
        i |= i >> 8;
        i |= i >> 16;
        return i + 1;
    }

    /**
     * parses the string as integer or returns the second parameter if it fails
     */
    @Environment(EnvType.CLIENT)
    public static int getInt(String value, int defaultValue) {
        return NumberUtils.toInt(value, defaultValue);
    }

    /**
     * Is the given value a power of two?  (1, 2, 4, 8, 16, ...)
     */
    public static boolean isPowerOfTwo(int value) {
        return value != 0 && (value & value - 1) == 0;
    }

    /**
     * Uses a B(2, 5) De Bruijn sequence and a lookup table to efficiently calculate the log-base-two of the given value. Optimized for cases where the input value is a power-of-two. If the input value is not a power-of-two, then subtract 1 from the return value.
     */
    public static int ceillog2(int value) {
        value = isPowerOfTwo(value) ? value : smallestEncompassingPowerOfTwo(value);
        return MULTIPLY_DE_BRUIJN_BIT_POSITION[(int)(value * 125613361L >> 27) & 31];
    }

    /**
     * Efficiently calculates the floor of the base-2 log of an integer value.  This is effectively the index of the highest bit that is set.  For example, if the number in binary is 0...100101, this will return 5.
     */
    public static int log2(int value) {
        return ceillog2(value) - (isPowerOfTwo(value) ? 0 : 1);
    }

    public static int roundUp(int i, int j) {
        if (j == 0) {
            return 0;
        }

        if (i == 0) {
            return j;
        }

        if (i < 0) {
            j *= -1;
        }

        int k = i % j;
        return k == 0 ? i : i + j - k;
    }

    /**
     * Makes an integer color from the given red, green, and blue float values
     */
    @Environment(EnvType.CLIENT)
    public static int color(float r, float g, float b) {
        return color(floor(r * 255.0F), floor(g * 255.0F), floor(b * 255.0F));
    }

    /**
     * Makes a single int color with the given red, green, and blue values.
     */
    @Environment(EnvType.CLIENT)
    public static int color(int r, int g, int b) {
        int i = r;
        i = (i << 8) + g;
        return (i << 8) + b;
    }

    public static float frac(float number) {
        return number - floor(number);
    }

    /**
     * Gets the decimal portion of the given double. For instance, {@code frac(5.5)} returns {@code .5}.
     */
    public static double frac(double number) {
        return number - lfloor(number);
    }

    public static long getSeed(Vec3i pos) {
        return getSeed(pos.getX(), pos.getY(), pos.getZ());
    }

    public static long getSeed(int x, int y, int z) {
        long l = x * 3129871 ^ z * 116129781L ^ y;
        l = l * l * 42317861L + l * 11L;
        return l >> 16;
    }

    public static UUID createInsecureUUID(Random rand) {
        long l = rand.nextLong() & -61441L | 16384L;
        long m = rand.nextLong() & 4611686018427387903L | Long.MIN_VALUE;
        return new UUID(l, m);
    }

    /**
     * Generates a random UUID using the shared random
     */
    public static UUID createInsecureUUID() {
        return createInsecureUUID(RANDOM);
    }

    public static double inverseLerp(double d, double e, double f) {
        return (d - e) / (f - e);
    }

    public static double atan2(double d, double e) {
        double f = e * e + d * d;
        if (Double.isNaN(f)) {
            return Double.NaN;
        }

        boolean bl = d < 0.0;
        if (bl) {
            d = -d;
        }

        boolean bl2 = e < 0.0;
        if (bl2) {
            e = -e;
        }

        boolean bl3 = d > e;
        if (bl3) {
            double g = e;
            e = d;
            d = g;
        }

        double h = fastInvSqrt(f);
        e *= h;
        d *= h;
        double i = FRAC_BIAS + d;
        int j = (int)Double.doubleToRawLongBits(i);
        double k = ASIN_TAB[j];
        double l = COS_TAB[j];
        double m = i - FRAC_BIAS;
        double n = d * l - e * m;
        double o = (6.0 + n * n) * n * 0.16666666666666666;
        double p = k + o;
        if (bl3) {
            p = (Math.PI / 2) - p;
        }

        if (bl2) {
            p = Math.PI - p;
        }

        if (bl) {
            p = -p;
        }

        return p;
    }

    @Environment(EnvType.CLIENT)
    public static float fastInvSqrt(float number) {
        float f = 0.5F * number;
        int i = Float.floatToIntBits(number);
        i = 1597463007 - (i >> 1);
        number = Float.intBitsToFloat(i);
        return number * (1.5F - f * number * number);
    }

    /**
     * Computes 1/sqrt(n) using <a href="https://en.wikipedia.org/wiki/Fast_inverse_square_root">the fast inverse square root</a> with a constant of 0x5FE6EB50C7B537AA.
     */
    public static double fastInvSqrt(double number) {
        double d = 0.5 * number;
        long l = Double.doubleToRawLongBits(number);
        l = 6910469410427058090L - (l >> 1);
        number = Double.longBitsToDouble(l);
        return number * (1.5 - d * number * number);
    }

    public static int hsvToRgb(float hue, float saturation, float value) {
        int i = (int)(hue * 6.0F) % 6;
        float f = hue * 6.0F - i;
        float g = value * (1.0F - saturation);
        float h = value * (1.0F - f * saturation);
        float j = value * (1.0F - (1.0F - f) * saturation);
        float k;
        float l;
        float m;
        switch (i) {
            case 0:
                k = value;
                l = j;
                m = g;
                break;
            case 1:
                k = h;
                l = value;
                m = g;
                break;
            case 2:
                k = g;
                l = value;
                m = j;
                break;
            case 3:
                k = g;
                l = h;
                m = value;
                break;
            case 4:
                k = j;
                l = g;
                m = value;
                break;
            case 5:
                k = value;
                l = g;
                m = h;
                break;
            default:
                throw new RuntimeException("Something went wrong when converting from HSV to RGB. Input was " + hue + ", " + saturation + ", " + value);
        }

        int fb = clamp((int)(k * 255.0F), 0, 255);
        int gb = clamp((int)(l * 255.0F), 0, 255);
        int hb = clamp((int)(m * 255.0F), 0, 255);
        return fb << 16 | gb << 8 | hb;
    }

    @Environment(EnvType.CLIENT)
    public static float fastInvCubeRoot(float number) {
        int i = Float.floatToIntBits(number);
        i = 1419967116 - i / 3;
        float f = Float.intBitsToFloat(i);
        f = 0.6666667F * f + 1.0F / (3.0F * f * f * number);
        return 0.6666667F * f + 1.0F / (3.0F * f * f * number);
    }

    public static int murmurHash3Mixer(int i) {
        i ^= i >>> 16;
        i *= -2048144789;
        i ^= i >>> 13;
        i *= -1028477387;
        return i ^ i >>> 16;
    }

    public static int binarySearch(int min, int max, IntPredicate isTargetBeforeOrAt) {
        int i = max - min;

        while (i > 0) {
            int j = i / 2;
            int k = min + j;
            if (isTargetBeforeOrAt.test(k)) {
                i = j;
            } else {
                min = k + 1;
                i -= j + 1;
            }
        }

        return min;
    }

    /**
     * Method for linear interpolation of floats
     * 
     * @param delta A value usually between 0 and 1 that indicates the percentage of the lerp. (0 will give the start value and 1 will give the end value)
     * @param start Start value for the lerp
     * @param end End value for the lerp
     */
    public static float lerp(float delta, float start, float end) {
        return start + delta * (end - start);
    }

    /**
     * Method for linear interpolation of doubles
     * 
     * @param delta A value usually between 0 and 1 that indicates the percentage of the lerp. (0 will give the start value and 1 will give the end value)
     * @param start Start value for the lerp
     * @param end End value for the lerp
     */
    public static double lerp(double delta, double start, double end) {
        return start + delta * (end - start);
    }

    public static double lerp2(double d, double e, double f, double g, double h, double i) {
        return lerp(e, lerp(d, f, g), lerp(d, h, i));
    }

    public static double lerp3(double d, double e, double f, double g, double h, double i, double j, double k, double l, double m, double n) {
        return lerp(f, lerp2(d, e, g, h, i, j), lerp2(d, e, k, l, m, n));
    }

    public static double smoothstep(double d) {
        return d * d * d * (d * (d * 6.0 - 15.0) + 10.0);
    }

    public static int sign(double x) {
        if (x == 0.0) {
            return 0;
        } else {
            return x > 0.0 ? 1 : -1;
        }
    }

    @Environment(EnvType.CLIENT)
    public static float rotLerp(float f, float g, float h) {
        return g + f * wrapDegrees(h - g);
    }

    @Deprecated
    public static float rotlerp(float f, float g, float h) {
        float i = g - f;

        while (i < -180.0F) {
            i += 360.0F;
        }

        while (i >= 180.0F) {
            i -= 360.0F;
        }

        return f + h * i;
    }

    public static float square(float value) {
        return value * value;
    }

    @Deprecated
    @Environment(EnvType.CLIENT)
    public static float rotWrap(double d) {
        while (d >= 180.0) {
            d -= 360.0;
        }

        while (d < -180.0) {
            d += 360.0;
        }

        return (float)d;
    }

    @Environment(EnvType.CLIENT)
    public static float triangleWave(float f, float g) {
        return (Math.abs(f % g - g * 0.5F) - g * 0.25F) / (g * 0.25F);
    }

    static {
        for (int i = 0; i < 257; i++) {
            double d = i / 256.0;
            double e = Math.asin(d);
            COS_TAB[i] = Math.cos(e);
            ASIN_TAB[i] = e;
        }
    }
}

