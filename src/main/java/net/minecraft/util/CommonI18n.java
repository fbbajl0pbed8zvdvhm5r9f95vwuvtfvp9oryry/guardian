package net.minecraft.util;

public class CommonI18n {
    private static Language LANGUAGE = Language.getInstance();
    private static Language EMPTY = new Language();

    public static String translate(String var0) {
        return LANGUAGE.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return LANGUAGE.translate(var0, var1);
    }

    public static String thisIsNotUsedAnyWhereAndThisMethodDoesNotWorkSoPleaseDoNotUseThis(String var0) {
        return EMPTY.translate(var0);
    }

    public static boolean hasTranslation(String var0) {
        return LANGUAGE.hasTranslation(var0);
    }

    public static long getTimeLoaded() {
        return LANGUAGE.getTimeLoaded();
    }
}

