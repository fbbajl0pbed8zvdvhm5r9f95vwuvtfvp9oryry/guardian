package net.minecraft.locale;

@Deprecated
public class I18n {
    private static final Language LANGUAGE = Language.getInstance();
    private static final Language DEFAULT_LANGUAGE = new Language();

    @Deprecated
    public static String translate(String string) {
        return LANGUAGE.translate(string);
    }

    @Deprecated
    public static String translate(String string, Object... objects) {
        return LANGUAGE.translate(string, objects);
    }

    @Deprecated
    public static String translateDefault(String string) {
        return DEFAULT_LANGUAGE.translate(string);
    }

    @Deprecated
    public static boolean hasTranslation(String string) {
        return LANGUAGE.hasTranslation(string);
    }

    public static long getLoadTime() {
        return LANGUAGE.getLoadTime();
    }
}

