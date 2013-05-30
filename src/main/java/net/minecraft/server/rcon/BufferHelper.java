package net.minecraft.server.rcon;

import java.io.UnsupportedEncodingException;

public class BufferHelper {
    public static char[] HEX_CHARS_LOOKUP = new char[]{'0', '1', '2', '3', '4', '5', '6', '7', '8', '9', 'a', 'b', 'c', 'd', 'e', 'f'};

    public static String getString(byte[] var0, int var1, int var2) {
        int var3 = var2 - 1;
        int var4 = var1 > var3 ? var3 : var1;

        while (0 != var0[var4] && var4 < var3) {
            var4++;
        }

        try {
            return new String(var0, var1, var4 - var1, "UTF-8");
        } catch (UnsupportedEncodingException var6) {
            var6.printStackTrace();
            return null;
        }
    }

    public static int getIntLE(byte[] var0, int var1) {
        return getIntLE(var0, var1, var0.length);
    }

    public static int getIntLE(byte[] var0, int var1, int var2) {
        return 0 > var2 - var1 - 4 ? 0 : var0[var1 + 3] << 24 | (var0[var1 + 2] & 0xFF) << 16 | (var0[var1 + 1] & 0xFF) << 8 | var0[var1] & 0xFF;
    }

    public static int getIntBE(byte[] var0, int var1, int var2) {
        return 0 > var2 - var1 - 4 ? 0 : var0[var1] << 24 | (var0[var1 + 1] & 0xFF) << 16 | (var0[var1 + 2] & 0xFF) << 8 | var0[var1 + 3] & 0xFF;
    }

    public static String toHex(byte var0) {
        return "" + HEX_CHARS_LOOKUP[(var0 & 240) >>> 4] + HEX_CHARS_LOOKUP[var0 & 15];
    }
}

