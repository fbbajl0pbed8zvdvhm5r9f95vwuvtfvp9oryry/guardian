package net.minecraft;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetector.Level;

public class SharedConstants {
    public static final Level NETTY_LEAK_DETECTION_LEVEL = Level.DISABLED;
    public static boolean isDevelopment = false;
    public static final char[] INVALID_STRUCTURE_FILE_CHARS = new char[]{'.', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"'};
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};

    public static boolean isValidChatChar(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    public static String stripInvalidChars(String string) {
        StringBuilder stringBuilder = new StringBuilder();

        for (char c : string.toCharArray()) {
            if (isValidChatChar(c)) {
                stringBuilder.append(c);
            }
        }

        return stringBuilder.toString();
    }

    static {
        ResourceLeakDetector.setLevel(NETTY_LEAK_DETECTION_LEVEL);
        CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES = false;
    }
}

