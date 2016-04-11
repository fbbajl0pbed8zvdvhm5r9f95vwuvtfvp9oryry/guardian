package net.minecraft.text;

import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class StringUtils {
    private static final Pattern PATTERN = Pattern.compile("(?i)\\u00A7[0-9A-FK-OR]");

    @Environment(EnvType.CLIENT)
    public static String getDurationString(int i) {
        int j = i / 20;
        int k = j / 60;
        j %= 60;
        return j < 10 ? k + ":0" + j : k + ":" + j;
    }

    @Environment(EnvType.CLIENT)
    public static String stripFormatting(String string) {
        return PATTERN.matcher(string).replaceAll("");
    }

    public static boolean isStringEmpty(@Nullable String string) {
        return org.apache.commons.lang3.StringUtils.isEmpty(string);
    }
}

