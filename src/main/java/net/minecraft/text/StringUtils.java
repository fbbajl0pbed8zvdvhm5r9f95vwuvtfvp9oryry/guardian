package net.minecraft.text;

import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class StringUtils {
    private static final Pattern PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");

    @Environment(EnvType.CLIENT)
    public static String getDurationString(int var0) {
        int var1 = var0 / 20;
        int var2 = var1 / 60;
        var1 %= 60;
        return var1 < 10 ? var2 + ":0" + var1 : var2 + ":" + var1;
    }

    @Environment(EnvType.CLIENT)
    public static String stripFormatting(String var0) {
        return PATTERN.matcher(var0).replaceAll("");
    }

    public static boolean isStringEmpty(String var0) {
        return org.apache.commons.lang3.StringUtils.isEmpty(var0);
    }
}

