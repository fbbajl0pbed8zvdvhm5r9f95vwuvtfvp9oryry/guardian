package net.minecraft.locale;

public class I18n {
    private static Language LANGUAGE = Language.getInstance();
    private static Language DEFAULT_LANGUAGE = new Language();

    public static String translate(String string) {
        return LANGUAGE.translate(string);
    }

    public static String translate(String string, Object... objects) {
        return LANGUAGE.translate(string, objects);
    }

    public static String translateDefault(String string) {
        return DEFAULT_LANGUAGE.translate(string);
    }

    public static boolean hasTranslation(String string) {
        return LANGUAGE.hasTranslation(string);
    }

    public static long getLoadTime() {
        return LANGUAGE.getLoadTime();
    }
}

