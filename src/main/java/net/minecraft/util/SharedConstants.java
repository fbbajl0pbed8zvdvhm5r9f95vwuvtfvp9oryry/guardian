package net.minecraft.util;

public class SharedConstants {
    public static final char[] INVALID_LEVEL_NAME_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

    public static boolean isValidChar(char var0) {
        return var0 != 167 && var0 >= ' ' && var0 != 127;
    }

    public static String stripInvalidChars(String var0) {
        StringBuilder var1 = new StringBuilder();

        for (char var5 : var0.toCharArray()) {
            if (isValidChar(var5)) {
                var1.append(var5);
            }
        }

        return var1.toString();
    }
}

