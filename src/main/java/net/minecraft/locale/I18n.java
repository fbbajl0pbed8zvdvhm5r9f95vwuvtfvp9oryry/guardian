package net.minecraft.locale;

public class I18n {
    private static Language LANGUAGE = Language.getInstance();

    public static String translate(String var0) {
        return LANGUAGE.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return LANGUAGE.translate(var0, var1);
    }
}

