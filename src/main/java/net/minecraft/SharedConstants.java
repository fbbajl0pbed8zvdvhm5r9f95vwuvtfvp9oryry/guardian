package net.minecraft;

import com.google.common.collect.ImmutableList;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetector.Level;
import java.util.List;
import net.minecraft.command.CommandExceptions;

public class SharedConstants {
    public static final Level NETTY_LEAK_DETECTION_LEVEL = Level.DISABLED;
    public static boolean isDevelopment;
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};
    public static final List<String> f_46771145 = ImmutableList.of(
        "CON",
        "PRN",
        "AUX",
        "NUL",
        "COM1",
        "COM2",
        "COM3",
        "COM4",
        "COM5",
        "COM6",
        "COM7",
        "COM8",
        "COM9",
        "LPT1",
        "LPT2",
        "LPT3",
        "LPT4",
        "LPT5",
        "LPT6",
        "LPT7",
        "LPT8",
        "LPT9"
    );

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
        CommandSyntaxException.BUILT_IN_EXCEPTIONS = new CommandExceptions();
    }
}

