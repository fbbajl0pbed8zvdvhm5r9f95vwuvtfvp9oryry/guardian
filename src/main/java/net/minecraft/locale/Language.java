package net.minecraft.locale;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.IllegalFormatException;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.apache.commons.io.IOUtils;

public class Language {
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    private static final Splitter TRANSLATION_SPLITTER = Splitter.on('=').limit(2);
    private static final Language INSTANCE = new Language();
    private final Map<String, String> translations = Maps.newHashMap();
    private long loadTime;

    public Language() {
        try {
            InputStream inputStream = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.lang");

            for (String string : IOUtils.readLines(inputStream, StandardCharsets.UTF_8)) {
                if (!string.isEmpty() && string.charAt(0) != '#') {
                    String[] strings = Iterables.toArray(TRANSLATION_SPLITTER.split(string), String.class);
                    if (strings != null && strings.length == 2) {
                        String string2 = strings[0];
                        String string3 = ILLEGAL_CHARACTERS_PATTERN.matcher(strings[1]).replaceAll("%$1s");
                        this.translations.put(string2, string3);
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
    public static synchronized void setTranslations(Map<String, String> map) {
        INSTANCE.translations.clear();
        INSTANCE.translations.putAll(map);
        INSTANCE.loadTime = System.currentTimeMillis();
    }

    public synchronized String translate(String string) {
        return this.translateKey(string);
    }

    public synchronized String translate(String string, Object... objects) {
        String string2 = this.translateKey(string);

        try {
            return String.format(string2, objects);
        } catch (IllegalFormatException illegalFormatException) {
            return "Format error: " + string2;
        }
    }

    private String translateKey(String string) {
        String string2 = this.translations.get(string);
        return string2 == null ? string : string2;
    }

    public synchronized boolean hasTranslation(String string) {
        return this.translations.containsKey(string);
    }

    public long getLoadTime() {
        return this.loadTime;
    }
}

