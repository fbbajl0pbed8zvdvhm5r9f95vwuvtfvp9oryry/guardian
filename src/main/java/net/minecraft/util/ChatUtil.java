package net.minecraft.util;

import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.lang3.StringUtils;

public class ChatUtil {
    private static final Pattern FORMATTING_PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");

    @Environment(EnvType.CLIENT)
    public static String ticksToString(int var0) {
        int var1 = var0 / 20;
        int var2 = var1 / 60;
        var1 %= 60;
        return var1 < 10 ? var2 + ":0" + var1 : var2 + ":" + var1;
    }

    @Environment(EnvType.CLIENT)
    public static String stripTextFormat(String var0) {
        return FORMATTING_PATTERN.matcher(var0).replaceAll("");
    }

    public static boolean isEmpty(String var0) {
        return StringUtils.isEmpty(var0);
    }
}

