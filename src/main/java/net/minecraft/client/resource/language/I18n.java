package net.minecraft.client.resource.language;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class I18n {
    private static TranslationStorage storage;

    static void setTranslationStorage(TranslationStorage var0) {
        storage = var0;
    }

    public static String method_5933(String var0) {
        return storage.method_5947(var0);
    }

    public static String translate(String var0, Object... var1) {
        return storage.translateAndFormat(var0, var1);
    }
}

