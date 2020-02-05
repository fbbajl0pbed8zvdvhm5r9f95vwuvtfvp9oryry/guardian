package net.minecraft;

import com.mojang.bridge.game.GameVersion;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.types.constant.NamespacedStringType;
import io.netty.util.ResourceLeakDetector;
import io.netty.util.ResourceLeakDetector.Level;
import java.time.Duration;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.commands.BrigadierExceptions;
import net.minecraft.util.datafix.schemas.NamespacedSchema;

public class SharedConstants {
    public static final ResourceLeakDetector.Level NETTY_LEAK_DETECTION;
    public static final long MAXIMUM_TICK_TIME_NANOS;
    public static boolean IS_RUNNING_IN_IDE;
    public static final char[] ILLEGAL_FILE_CHARACTERS;
    private static GameVersion CURRENT_VERSION;

    public static boolean isAllowedChatCharacter(char c) {
        return c != 167 && c >= ' ' && c != 127;
    }

    public static String filterText(String string) {
        StringBuilder stringBuilder = new StringBuilder();
        char[] var2 = string.toCharArray();
        int var3 = var2.length;

        for(int var4 = 0; var4 < var3; ++var4) {
            char c = var2[var4];
            if (isAllowedChatCharacter(c)) {
                stringBuilder.append(c);
            }
        }

        return stringBuilder.toString();
    }

    @Environment(EnvType.CLIENT)
    public static String filterUnicodeSupplementary(String string) {
        StringBuilder stringBuilder = new StringBuilder();

        for(int i = 0; i < string.length(); i = string.offsetByCodePoints(i, 1)) {
            int j = string.codePointAt(i);
            if (!Character.isSupplementaryCodePoint(j)) {
                stringBuilder.appendCodePoint(j);
            } else {
                stringBuilder.append('�');
            }
        }

        return stringBuilder.toString();
    }

    public static GameVersion getCurrentVersion() {
        if (CURRENT_VERSION == null) {
            CURRENT_VERSION = DetectedVersion.tryDetectVersion();
        }

        return CURRENT_VERSION;
    }

    static {
        NETTY_LEAK_DETECTION = Level.DISABLED;
        MAXIMUM_TICK_TIME_NANOS = Duration.ofMillis(300L).toNanos();
        ILLEGAL_FILE_CHARACTERS = new char[]{'/', '\n', '\r', '\t', '\u0000', '\f', '`', '?', '*', '\\', '<', '>', '|', '"', ':'};
        ResourceLeakDetector.setLevel(NETTY_LEAK_DETECTION);
        CommandSyntaxException.ENABLE_COMMAND_STACK_TRACES = false;
        CommandSyntaxException.BUILT_IN_EXCEPTIONS = new BrigadierExceptions();
        NamespacedStringType.ENSURE_NAMESPACE = NamespacedSchema::ensureNamespaced;
    }
}

