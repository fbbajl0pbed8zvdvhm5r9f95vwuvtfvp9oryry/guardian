package net.minecraft;

import net.minecraft.util.math.Direction;

public class SharedConstants {
    public static final int WEST = Direction.WEST.getId();
    public static final int DOWN = Direction.DOWN.getId();
    public static final int NORTH = Direction.NORTH.getId();
    public static final int EAST = Direction.EAST.getId();
    public static final int UP = Direction.UP.getId();
    public static final int SOUTH = Direction.SOUTH.getId();
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

    public static boolean isValidChatChar(char var0) {
        return var0 != 167 && var0 >= ' ' && var0 != 127;
    }

    public static String stripInvalidChars(String var0) {
        StringBuilder var1 = new StringBuilder();

        for (char var5 : var0.toCharArray()) {
            if (isValidChatChar(var5)) {
                var1.append(var5);
            }
        }

        return var1.toString();
    }
}

