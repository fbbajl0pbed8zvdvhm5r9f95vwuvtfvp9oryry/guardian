package net.minecraft;

import com.mojang.bridge.game.GameVersion;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.types.constant.NamespacedStringType;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetector.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.command.CommandExceptions;
import net.minecraft.unmapped.C_94094483;
import net.minecraft.util.datafix.NamespacedSchema;

public class SharedConstants {
    public static final Level NETTY_LEAK_DETECTION_LEVEL = Level.DISABLED;
    public static boolean isDevelopment;
    public static final char[] INVALID_FILE_CHARS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};
    private static GameVersion f_00062916;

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

    @Environment(EnvType.CLIENT)
    public static String m_54343197(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        int i = 0;

        while (i < string.length()) {
            int j = string.codePointAt(i);
            if (!Character.isSupplementaryCodePoint(j)) {
                stringBuilder.appendCodePoint(j);
            } else {
                stringBuilder.append('�');
            }

            i = string.offsetByCodePoints(i, 1);
        }

        return stringBuilder.toString();
    }

    public static GameVersion m_66841122() {
        if (f_00062916 == null) {
            f_00062916 = C_94094483.m_36908319();
        }

        return f_00062916;
    }

    static {
        ResourceLeakDetector.setLevel(NETTY_LEAK_DETECTION_LEVEL);
        CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES = false;
        CommandSyntaxException.BUILT_IN_EXCEPTIONS = new CommandExceptions();
        NamespacedStringType.ENSURE_NAMESPACE = NamespacedSchema::ensureNamespaced;
    }
}

