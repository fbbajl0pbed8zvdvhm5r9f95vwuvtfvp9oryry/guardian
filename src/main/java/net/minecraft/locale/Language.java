package net.minecraft.locale;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.IllegalFormatException;
import java.util.Map;
import java.util.Properties;
import java.util.Map.Entry;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class Language {
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    private static Language INSTANCE = new Language();
    private Properties translations = new Properties();

    public Language() {
        this.load();
    }

    static Language getInstance() {
        return INSTANCE;
    }

    @Environment(EnvType.CLIENT)
    public static synchronized void setTranslations(Map var0) {
        for (Entry var2 : var0.entrySet()) {
            INSTANCE.translations.setProperty((String)var2.getKey(), (String)var2.getValue());
        }
    }

    public synchronized void load() {
        Properties var1 = new Properties();

        try {
            BufferedReader var2 = new BufferedReader(new InputStreamReader(Language.class.getResourceAsStream("/assets/minecraft/lang/en_US.lang"), "UTF-8"));

            for (String var3 = var2.readLine(); var3 != null; var3 = var2.readLine()) {
                var3 = var3.trim();
                if (!var3.startsWith("#")) {
                    String[] var4 = var3.split("=");
                    if (var4 != null && var4.length == 2) {
                        String var5 = var4[0];
                        String var6 = var4[1];
                        Matcher var7 = ILLEGAL_CHARACTERS_PATTERN.matcher(var6);
                        var6 = var7.replaceAll("%$1s");
                        var1.setProperty(var5, var6);
                    }
                }
            }
        } catch (IOException var8) {
        }

        this.translations = var1;
    }

    public synchronized String translate(String var1) {
        return this.translations.getProperty(var1, var1);
    }

    public synchronized String translate(String var1, Object... var2) {
        String var3 = this.translations.getProperty(var1, var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }

    public synchronized boolean hasTranslation(String var1) {
        return this.translations.containsKey(var1);
    }
}

