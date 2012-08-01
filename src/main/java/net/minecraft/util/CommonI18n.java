package net.minecraft.util;

public class CommonI18n {
    private static Language LANGUAGE = Language.getInstance();

    public static String translate(String var0) {
        return LANGUAGE.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return LANGUAGE.translate(var0, var1);
    }
}

