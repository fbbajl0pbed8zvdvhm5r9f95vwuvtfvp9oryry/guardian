package net.minecraft.client.resource.language;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class I18n {
    private static Locale locale;

    static void setLocale(Locale locale) {
        I18n.locale = locale;
    }

    public static String translate(String string, Object... objects) {
        return locale.translate(string, objects);
    }

    public static boolean hasTranslation(String string) {
        return locale.hasTranslation(string);
    }
}

