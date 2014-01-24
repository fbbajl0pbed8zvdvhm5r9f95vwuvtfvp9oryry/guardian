package net.minecraft.locale;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.util.IllegalFormatException;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.Charsets;
import org.apache.commons.io.IOUtils;

public class Language {
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    private static final Splitter TRANSLATION_SPLITTER = Splitter.on('=').limit(2);
    private static Language INSTANCE = new Language();
    private final Map translations = Maps.newHashMap();
    private long loadTime;

    public Language() {
        try {
            InputStream var1 = Language.class.getResourceAsStream("/assets/minecraft/lang/en_US.lang");

            for (String var3 : IOUtils.readLines(var1, Charsets.UTF_8)) {
                if (!var3.isEmpty() && var3.charAt(0) != '#') {
                    String[] var4 = Iterables.toArray(TRANSLATION_SPLITTER.split(var3), String.class);
                    if (var4 != null && var4.length == 2) {
                        String var5 = var4[0];
                        String var6 = ILLEGAL_CHARACTERS_PATTERN.matcher(var4[1]).replaceAll("%$1s");
                        this.translations.put(var5, var6);
                    }
                }
            }

            this.loadTime = System.currentTimeMillis();
        } catch (IOException var7) {
        }
    }

    static Language getInstance() {
        return INSTANCE;
    }

    @Environment(EnvType.CLIENT)
    public static synchronized void setTranslations(Map var0) {
        INSTANCE.translations.clear();
        INSTANCE.translations.putAll(var0);
        INSTANCE.loadTime = System.currentTimeMillis();
    }

    public synchronized String translate(String var1) {
        return this.translateKey(var1);
    }

    public synchronized String translate(String var1, Object... var2) {
        String var3 = this.translateKey(var1);

        try {
            return String.format(var3, var2);
        } catch (IllegalFormatException var5) {
            return "Format error: " + var3;
        }
    }

    private String translateKey(String var1) {
        String var2 = (String)this.translations.get(var1);
        return var2 == null ? var1 : var2;
    }

    public synchronized boolean hasTranslation(String var1) {
        return this.translations.containsKey(var1);
    }

    public long getLoadTime() {
        return this.loadTime;
    }
}

