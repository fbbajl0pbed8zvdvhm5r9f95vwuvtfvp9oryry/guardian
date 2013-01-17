package com.fasterxml.jackson.core;

import java.util.Arrays;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class Base64Variant {
    static final char PADDING_CHAR_NONE = '\u0000';
    public static final int BASE64_VALUE_INVALID = -1;
    public static final int BASE64_VALUE_PADDING = -2;
    private final int[] _asciiToBase64 = new int[128];
    private final char[] _base64ToAsciiC = new char[64];
    private final byte[] _base64ToAsciiB = new byte[64];
    final String _name;
    final boolean _usesPadding;
    final char _paddingChar;
    final int _maxLineLength;

    public Base64Variant(String var1, String var2, boolean var3, char var4, int var5) {
        this._name = var1;
        this._usesPadding = var3;
        this._paddingChar = var4;
        this._maxLineLength = var5;
        int var6 = var2.length();
        if (var6 != 64) {
            throw new IllegalArgumentException("Base64Alphabet length must be exactly 64 (was " + var6 + ")");
        }

        var2.getChars(0, var6, this._base64ToAsciiC, 0);
        Arrays.fill(this._asciiToBase64, -1);
        int var7 = 0;

        while (var7 < var6) {
            char var8 = this._base64ToAsciiC[var7];
            this._base64ToAsciiB[var7] = (byte)var8;
            this._asciiToBase64[var8] = var7++;
        }

        if (var3) {
            this._asciiToBase64[var4] = -2;
        }
    }

    public Base64Variant(Base64Variant var1, String var2, int var3) {
        this(var1, var2, var1._usesPadding, var1._paddingChar, var3);
    }

    public Base64Variant(Base64Variant var1, String var2, boolean var3, char var4, int var5) {
        this._name = var2;
        byte[] var6 = var1._base64ToAsciiB;
        System.arraycopy(var6, 0, this._base64ToAsciiB, 0, var6.length);
        char[] var7 = var1._base64ToAsciiC;
        System.arraycopy(var7, 0, this._base64ToAsciiC, 0, var7.length);
        int[] var8 = var1._asciiToBase64;
        System.arraycopy(var8, 0, this._asciiToBase64, 0, var8.length);
        this._usesPadding = var3;
        this._paddingChar = var4;
        this._maxLineLength = var5;
    }

    public String getName() {
        return this._name;
    }

    public boolean usesPadding() {
        return this._usesPadding;
    }

    public boolean usesPaddingChar(char var1) {
        return var1 == this._paddingChar;
    }

    public boolean usesPaddingChar(int var1) {
        return var1 == this._paddingChar;
    }

    public char getPaddingChar() {
        return this._paddingChar;
    }

    public byte getPaddingByte() {
        return (byte)this._paddingChar;
    }

    public int getMaxLineLength() {
        return this._maxLineLength;
    }

    public int decodeBase64Char(char var1) {
        char var2 = var1;
        return var2 <= 127 ? this._asciiToBase64[var2] : -1;
    }

    public int decodeBase64Char(int var1) {
        return var1 <= 127 ? this._asciiToBase64[var1] : -1;
    }

    public int decodeBase64Byte(byte var1) {
        byte var2 = var1;
        return var2 <= 127 ? this._asciiToBase64[var2] : -1;
    }

    public char encodeBase64BitsAsChar(int var1) {
        return this._base64ToAsciiC[var1];
    }

    public int encodeBase64Chunk(int var1, char[] var2, int var3) {
        var2[var3++] = this._base64ToAsciiC[var1 >> 18 & 63];
        var2[var3++] = this._base64ToAsciiC[var1 >> 12 & 63];
        var2[var3++] = this._base64ToAsciiC[var1 >> 6 & 63];
        var2[var3++] = this._base64ToAsciiC[var1 & 63];
        return var3;
    }

    public void encodeBase64Chunk(StringBuilder var1, int var2) {
        var1.append(this._base64ToAsciiC[var2 >> 18 & 63]);
        var1.append(this._base64ToAsciiC[var2 >> 12 & 63]);
        var1.append(this._base64ToAsciiC[var2 >> 6 & 63]);
        var1.append(this._base64ToAsciiC[var2 & 63]);
    }

    public int encodeBase64Partial(int var1, int var2, char[] var3, int var4) {
        var3[var4++] = this._base64ToAsciiC[var1 >> 18 & 63];
        var3[var4++] = this._base64ToAsciiC[var1 >> 12 & 63];
        if (this._usesPadding) {
            var3[var4++] = var2 == 2 ? this._base64ToAsciiC[var1 >> 6 & 63] : this._paddingChar;
            var3[var4++] = this._paddingChar;
        } else if (var2 == 2) {
            var3[var4++] = this._base64ToAsciiC[var1 >> 6 & 63];
        }

        return var4;
    }

    public void encodeBase64Partial(StringBuilder var1, int var2, int var3) {
        var1.append(this._base64ToAsciiC[var2 >> 18 & 63]);
        var1.append(this._base64ToAsciiC[var2 >> 12 & 63]);
        if (this._usesPadding) {
            var1.append(var3 == 2 ? this._base64ToAsciiC[var2 >> 6 & 63] : this._paddingChar);
            var1.append(this._paddingChar);
        } else if (var3 == 2) {
            var1.append(this._base64ToAsciiC[var2 >> 6 & 63]);
        }
    }

    public byte encodeBase64BitsAsByte(int var1) {
        return this._base64ToAsciiB[var1];
    }

    public int encodeBase64Chunk(int var1, byte[] var2, int var3) {
        var2[var3++] = this._base64ToAsciiB[var1 >> 18 & 63];
        var2[var3++] = this._base64ToAsciiB[var1 >> 12 & 63];
        var2[var3++] = this._base64ToAsciiB[var1 >> 6 & 63];
        var2[var3++] = this._base64ToAsciiB[var1 & 63];
        return var3;
    }

    public int encodeBase64Partial(int var1, int var2, byte[] var3, int var4) {
        var3[var4++] = this._base64ToAsciiB[var1 >> 18 & 63];
        var3[var4++] = this._base64ToAsciiB[var1 >> 12 & 63];
        if (this._usesPadding) {
            byte var5 = (byte)this._paddingChar;
            var3[var4++] = var2 == 2 ? this._base64ToAsciiB[var1 >> 6 & 63] : var5;
            var3[var4++] = var5;
        } else if (var2 == 2) {
            var3[var4++] = this._base64ToAsciiB[var1 >> 6 & 63];
        }

        return var4;
    }

    public String encode(byte[] var1) {
        return this.encode(var1, false);
    }

    public String encode(byte[] var1, boolean var2) {
        int var3 = var1.length;
        int var5 = var3 + (var3 >> 2) + (var3 >> 3);
        StringBuilder var4 = new StringBuilder(var5);
        if (var2) {
            var4.append('"');
        }

        var5 = this.getMaxLineLength() >> 2;
        int var6 = 0;
        int var7 = var3 - 3;

        while (var6 <= var7) {
            int var8 = var1[var6++] << 8;
            var8 |= var1[var6++] & 255;
            var8 = var8 << 8 | var1[var6++] & 255;
            this.encodeBase64Chunk(var4, var8);
            if (--var5 <= 0) {
                var4.append('\\');
                var4.append('n');
                var5 = this.getMaxLineLength() >> 2;
            }
        }

        int var17 = var3 - var6;
        if (var17 > 0) {
            int var9 = var1[var6++] << 16;
            if (var17 == 2) {
                var9 |= (var1[var6++] & 255) << 8;
            }

            this.encodeBase64Partial(var4, var9, var17);
        }

        if (var2) {
            var4.append('"');
        }

        return var4.toString();
    }

    @Override
    public String toString() {
        return this._name;
    }
}

