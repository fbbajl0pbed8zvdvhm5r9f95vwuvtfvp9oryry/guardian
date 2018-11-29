package net.minecraft;

import com.mojang.bridge.game.GameVersion;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.types.constant.NamespacedStringType;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetector.Level;
import net.minecraft.command.CommandExceptions;
import net.minecraft.unmapped.C_7691183;
import net.minecraft.util.datafix.NamespacedSchema;

public class SharedConstants {
    public static final Level NETTY_LEAK_DETECTION_LEVEL = Level.DISABLED;
    public static boolean isDevelopment;
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};
    private static GameVersion f_4681105;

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

    public static GameVersion m_0171173() {
        if (f_4681105 == null) {
            f_4681105 = C_7691183.m_3290895();
        }

        return f_4681105;
    }

    static {
        ResourceLeakDetector.setLevel(NETTY_LEAK_DETECTION_LEVEL);
        CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES = false;
        CommandSyntaxException.BUILT_IN_EXCEPTIONS = new CommandExceptions();
        NamespacedStringType.ENSURE_NAMESPACE = NamespacedSchema::ensureNamespaced;
    }
}

