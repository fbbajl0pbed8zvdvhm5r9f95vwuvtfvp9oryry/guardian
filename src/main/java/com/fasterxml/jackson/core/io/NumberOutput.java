package com.fasterxml.jackson.core.io;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NumberOutput {
    private static final char NULL_CHAR = '\u0000';
    private static int MILLION = 1000000;
    private static int BILLION = 1000000000;
    private static long TEN_BILLION_L = 10000000000L;
    private static long THOUSAND_L = 1000L;
    private static long MIN_INT_AS_LONG = -2147483648L;
    private static long MAX_INT_AS_LONG = 2147483647L;
    static final String SMALLEST_LONG = String.valueOf(Long.MIN_VALUE);
    static final char[] LEADING_TRIPLETS = new char[4000];
    static final char[] FULL_TRIPLETS = new char[4000];
    static final byte[] FULL_TRIPLETS_B;
    static final String[] sSmallIntStrs;
    static final String[] sSmallIntStrs2;

    public static int outputInt(int var0, char[] var1, int var2) {
        if (var0 < 0) {
            if (var0 == Integer.MIN_VALUE) {
                return outputLong(var0, var1, var2);
            }

            var1[var2++] = '-';
            var0 = -var0;
        }

        if (var0 < MILLION) {
            if (var0 < 1000) {
                if (var0 < 10) {
                    var1[var2++] = (char)(48 + var0);
                } else {
                    var2 = outputLeadingTriplet(var0, var1, var2);
                }
            } else {
                int var13 = var0 / 1000;
                var0 -= var13 * 1000;
                var2 = outputLeadingTriplet(var13, var1, var2);
                var2 = outputFullTriplet(var0, var1, var2);
            }

            return var2;
        } else {
            boolean var3 = var0 >= BILLION;
            if (var3) {
                var0 -= BILLION;
                if (var0 >= BILLION) {
                    var0 -= BILLION;
                    var1[var2++] = '2';
                } else {
                    var1[var2++] = '1';
                }
            }

            int var4 = var0 / 1000;
            int var5 = var0 - var4 * 1000;
            var0 = var4;
            var4 /= 1000;
            int var6 = var0 - var4 * 1000;
            if (var3) {
                var2 = outputFullTriplet(var4, var1, var2);
            } else {
                var2 = outputLeadingTriplet(var4, var1, var2);
            }

            var2 = outputFullTriplet(var6, var1, var2);
            return outputFullTriplet(var5, var1, var2);
        }
    }

    public static int outputInt(int var0, byte[] var1, int var2) {
        if (var0 < 0) {
            if (var0 == Integer.MIN_VALUE) {
                return outputLong(var0, var1, var2);
            }

            var1[var2++] = 45;
            var0 = -var0;
        }

        if (var0 < MILLION) {
            if (var0 < 1000) {
                if (var0 < 10) {
                    var1[var2++] = (byte)(48 + var0);
                } else {
                    var2 = outputLeadingTriplet(var0, var1, var2);
                }
            } else {
                int var13 = var0 / 1000;
                var0 -= var13 * 1000;
                var2 = outputLeadingTriplet(var13, var1, var2);
                var2 = outputFullTriplet(var0, var1, var2);
            }

            return var2;
        } else {
            boolean var3 = var0 >= BILLION;
            if (var3) {
                var0 -= BILLION;
                if (var0 >= BILLION) {
                    var0 -= BILLION;
                    var1[var2++] = 50;
                } else {
                    var1[var2++] = 49;
                }
            }

            int var4 = var0 / 1000;
            int var5 = var0 - var4 * 1000;
            var0 = var4;
            var4 /= 1000;
            int var6 = var0 - var4 * 1000;
            if (var3) {
                var2 = outputFullTriplet(var4, var1, var2);
            } else {
                var2 = outputLeadingTriplet(var4, var1, var2);
            }

            var2 = outputFullTriplet(var6, var1, var2);
            return outputFullTriplet(var5, var1, var2);
        }
    }

    public static int outputLong(long var0, char[] var2, int var3) {
        if (var0 < 0L) {
            if (var0 > MIN_INT_AS_LONG) {
                return outputInt((int)var0, var2, var3);
            }

            if (var0 == Long.MIN_VALUE) {
                int var4 = SMALLEST_LONG.length();
                SMALLEST_LONG.getChars(0, var4, var2, var3);
                return var3 + var4;
            }

            var2[var3++] = '-';
            var0 = -var0;
        } else if (var0 <= MAX_INT_AS_LONG) {
            return outputInt((int)var0, var2, var3);
        }

        int var10 = var3;
        var3 += calcLongStrLength(var0);
        int var5 = var3;

        while (var0 > MAX_INT_AS_LONG) {
            var5 -= 3;
            long var6 = var0 / THOUSAND_L;
            int var8 = (int)(var0 - var6 * THOUSAND_L);
            outputFullTriplet(var8, var2, var5);
            var0 = var6;
        }

        int var11 = (int)var0;

        while (var11 >= 1000) {
            var5 -= 3;
            int var7 = var11 / 1000;
            int var12 = var11 - var7 * 1000;
            outputFullTriplet(var12, var2, var5);
            var11 = var7;
        }

        outputLeadingTriplet(var11, var2, var10);
        return var3;
    }

    public static int outputLong(long var0, byte[] var2, int var3) {
        if (var0 < 0L) {
            if (var0 > MIN_INT_AS_LONG) {
                return outputInt((int)var0, var2, var3);
            }

            if (var0 == Long.MIN_VALUE) {
                int var4 = SMALLEST_LONG.length();

                for (int var5 = 0; var5 < var4; var5++) {
                    var2[var3++] = (byte)SMALLEST_LONG.charAt(var5);
                }

                return var3;
            }

            var2[var3++] = 45;
            var0 = -var0;
        } else if (var0 <= MAX_INT_AS_LONG) {
            return outputInt((int)var0, var2, var3);
        }

        int var10 = var3;
        var3 += calcLongStrLength(var0);
        int var11 = var3;

        while (var0 > MAX_INT_AS_LONG) {
            var11 -= 3;
            long var6 = var0 / THOUSAND_L;
            int var8 = (int)(var0 - var6 * THOUSAND_L);
            outputFullTriplet(var8, var2, var11);
            var0 = var6;
        }

        int var12 = (int)var0;

        while (var12 >= 1000) {
            var11 -= 3;
            int var7 = var12 / 1000;
            int var13 = var12 - var7 * 1000;
            outputFullTriplet(var13, var2, var11);
            var12 = var7;
        }

        outputLeadingTriplet(var12, var2, var10);
        return var3;
    }

    public static String toString(int var0) {
        if (var0 < sSmallIntStrs.length) {
            if (var0 >= 0) {
                return sSmallIntStrs[var0];
            }

            int var1 = -var0 - 1;
            if (var1 < sSmallIntStrs2.length) {
                return sSmallIntStrs2[var1];
            }
        }

        return Integer.toString(var0);
    }

    public static String toString(long var0) {
        return var0 <= 2147483647L && var0 >= -2147483648L ? toString((int)var0) : Long.toString(var0);
    }

    public static String toString(double var0) {
        return Double.toString(var0);
    }

    private static int outputLeadingTriplet(int var0, char[] var1, int var2) {
        int var3 = var0 << 2;
        char var4 = LEADING_TRIPLETS[var3++];
        if (var4 != 0) {
            var1[var2++] = var4;
        }

        var4 = LEADING_TRIPLETS[var3++];
        if (var4 != 0) {
            var1[var2++] = var4;
        }

        var1[var2++] = LEADING_TRIPLETS[var3];
        return var2;
    }

    private static int outputLeadingTriplet(int var0, byte[] var1, int var2) {
        int var3 = var0 << 2;
        char var4 = LEADING_TRIPLETS[var3++];
        if (var4 != 0) {
            var1[var2++] = (byte)var4;
        }

        var4 = LEADING_TRIPLETS[var3++];
        if (var4 != 0) {
            var1[var2++] = (byte)var4;
        }

        var1[var2++] = (byte)LEADING_TRIPLETS[var3];
        return var2;
    }

    private static int outputFullTriplet(int var0, char[] var1, int var2) {
        int var3 = var0 << 2;
        var1[var2++] = FULL_TRIPLETS[var3++];
        var1[var2++] = FULL_TRIPLETS[var3++];
        var1[var2++] = FULL_TRIPLETS[var3];
        return var2;
    }

    private static int outputFullTriplet(int var0, byte[] var1, int var2) {
        int var3 = var0 << 2;
        var1[var2++] = FULL_TRIPLETS_B[var3++];
        var1[var2++] = FULL_TRIPLETS_B[var3++];
        var1[var2++] = FULL_TRIPLETS_B[var3];
        return var2;
    }

    private static int calcLongStrLength(long var0) {
        int var2 = 10;

        for (long var3 = TEN_BILLION_L; var0 >= var3 && var2 != 19; var3 = (var3 << 3) + (var3 << 1)) {
            var2++;
        }

        return var2;
    }

    static {
        byte var0 = 0;

        for (int var1 = 0; var1 < 10; var1++) {
            char var2 = (char)(48 + var1);
            char var3 = var1 == 0 ? '\u0000' : var2;

            for (int var4 = 0; var4 < 10; var4++) {
                char var5 = (char)(48 + var4);
                char var6 = var1 == 0 && var4 == 0 ? '\u0000' : var5;

                for (int var7 = 0; var7 < 10; var7++) {
                    char var8 = (char)(48 + var7);
                    LEADING_TRIPLETS[var0] = var3;
                    LEADING_TRIPLETS[var0 + 1] = var6;
                    LEADING_TRIPLETS[var0 + 2] = var8;
                    FULL_TRIPLETS[var0] = var2;
                    FULL_TRIPLETS[var0 + 1] = var5;
                    FULL_TRIPLETS[var0 + 2] = var8;
                    var0 += 4;
                }
            }
        }

        FULL_TRIPLETS_B = new byte[4000];

        for (int var9 = 0; var9 < 4000; var9++) {
            FULL_TRIPLETS_B[var9] = (byte)FULL_TRIPLETS[var9];
        }

        sSmallIntStrs = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10"};
        sSmallIntStrs2 = new String[]{"-1", "-2", "-3", "-4", "-5", "-6", "-7", "-8", "-9", "-10"};
    }
}

