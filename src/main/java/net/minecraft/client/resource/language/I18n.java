package net.minecraft.client.resource.language;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class I18n {
    private static Locale locale;

    static void setLocale(Locale var0) {
        locale = var0;
    }

    public static String translate(String var0) {
        return locale.translate(var0);
    }

    public static String translate(String var0, Object... var1) {
        return locale.translate(var0, var1);
    }
}

