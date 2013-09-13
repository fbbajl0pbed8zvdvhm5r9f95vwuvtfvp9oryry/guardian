package net.minecraft.locale;

public class I18n {
    private static Language LANGUAGE = Language.getInstance();
    private static Language DEFAULT_LANGUAGE = new Language();

    public static String translate(String var0) {
        return LANGUAGE.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return LANGUAGE.translate(var0, var1);
    }

    public static String translateDefault(String var0) {
        return DEFAULT_LANGUAGE.translate(var0);
    }

    public static boolean hasTranslation(String var0) {
        return LANGUAGE.hasTranslation(var0);
    }

    public static long getLoadTime() {
        return LANGUAGE.getLoadTime();
    }
}

