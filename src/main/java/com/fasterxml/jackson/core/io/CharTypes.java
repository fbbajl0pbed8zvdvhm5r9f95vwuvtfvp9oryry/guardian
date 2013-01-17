package com.fasterxml.jackson.core.io;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class CharTypes {
    private static final char[] HEX_CHARS = "0123456789ABCDEF".toCharArray();
    private static final byte[] HEX_BYTES;
    static final int[] sInputCodes;
    static final int[] sInputCodesUtf8;
    static final int[] sInputCodesJsNames;
    static final int[] sInputCodesUtf8JsNames;
    static final int[] sInputCodesComment;
    static final int[] sOutputEscapes128;
    static final int[] sHexValues;

    public static final int[] getInputCodeLatin1() {
        return sInputCodes;
    }

    public static final int[] getInputCodeUtf8() {
        return sInputCodesUtf8;
    }

    public static final int[] getInputCodeLatin1JsNames() {
        return sInputCodesJsNames;
    }

    public static final int[] getInputCodeUtf8JsNames() {
        return sInputCodesUtf8JsNames;
    }

    public static final int[] getInputCodeComment() {
        return sInputCodesComment;
    }

    public static final int[] get7BitOutputEscapes() {
        return sOutputEscapes128;
    }

    public static int charToHex(int var0) {
        return var0 > 127 ? -1 : sHexValues[var0];
    }

    public static void appendQuoted(StringBuilder var0, String var1) {
        int[] var2 = sOutputEscapes128;
        int var3 = var2.length;
        int var4 = 0;

        for (int var5 = var1.length(); var4 < var5; var4++) {
            char var6 = var1.charAt(var4);
            if (var6 < var3 && var2[var6] != 0) {
                var0.append('\\');
                int var7 = var2[var6];
                if (var7 < 0) {
                    var0.append('u');
                    var0.append('0');
                    var0.append('0');
                    int var8 = -(var7 + 1);
                    var0.append(HEX_CHARS[var8 >> 4]);
                    var0.append(HEX_CHARS[var8 & 15]);
                } else {
                    var0.append((char)var7);
                }
            } else {
                var0.append(var6);
            }
        }
    }

    public static char[] copyHexChars() {
        return (char[])HEX_CHARS.clone();
    }

    public static byte[] copyHexBytes() {
        return (byte[])HEX_BYTES.clone();
    }

    static {
        int var0 = HEX_CHARS.length;
        HEX_BYTES = new byte[var0];

        for (int var1 = 0; var1 < var0; var1++) {
            HEX_BYTES[var1] = (byte)HEX_CHARS[var1];
        }

        int[] var3 = new int[256];

        for (int var10 = 0; var10 < 32; var10++) {
            var3[var10] = -1;
        }

        var3[34] = 1;
        var3[92] = 1;
        sInputCodes = var3;
        int[] var4 = new int[sInputCodes.length];
        System.arraycopy(sInputCodes, 0, var4, 0, sInputCodes.length);

        for (int var11 = 128; var11 < 256; var11++) {
            byte var2;
            if ((var11 & 224) == 192) {
                var2 = 2;
            } else if ((var11 & 240) == 224) {
                var2 = 3;
            } else if ((var11 & 248) == 240) {
                var2 = 4;
            } else {
                var2 = -1;
            }

            var4[var11] = var2;
        }

        sInputCodesUtf8 = var4;
        int[] var5 = new int[256];
        Arrays.fill(var5, -1);

        for (int var12 = 33; var12 < 256; var12++) {
            if (Character.isJavaIdentifierPart((char)var12)) {
                var5[var12] = 0;
            }
        }

        var5[64] = 0;
        var5[35] = 0;
        var5[42] = 0;
        var5[45] = 0;
        var5[43] = 0;
        sInputCodesJsNames = var5;
        int[] var6 = new int[256];
        System.arraycopy(sInputCodesJsNames, 0, var6, 0, sInputCodesJsNames.length);
        Arrays.fill(var6, 128, 128, 0);
        sInputCodesUtf8JsNames = var6;
        sInputCodesComment = new int[256];
        System.arraycopy(sInputCodesUtf8, 128, sInputCodesComment, 128, 128);
        Arrays.fill(sInputCodesComment, 0, 32, -1);
        sInputCodesComment[9] = 0;
        sInputCodesComment[10] = 10;
        sInputCodesComment[13] = 13;
        sInputCodesComment[42] = 42;
        int[] var7 = new int[128];

        for (int var13 = 0; var13 < 32; var13++) {
            var7[var13] = -1;
        }

        var7[34] = 34;
        var7[92] = 92;
        var7[8] = 98;
        var7[9] = 116;
        var7[12] = 102;
        var7[10] = 110;
        var7[13] = 114;
        sOutputEscapes128 = var7;
        sHexValues = new int[128];
        Arrays.fill(sHexValues, -1);
        var0 = 0;

        while (var0 < 10) {
            sHexValues[48 + var0] = var0++;
        }

        for (int var9 = 0; var9 < 6; var9++) {
            sHexValues[97 + var9] = 10 + var9;
            sHexValues[65 + var9] = 10 + var9;
        }
    }
}

