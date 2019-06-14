package net.minecraft.locale;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Language {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    private static final Language INSTANCE = new Language();
    private final Map<String, String> translations = Maps.newHashMap();
    private long loadTime;

    public Language() {
        try (InputStream inputStream = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json")) {
            JsonElement jsonElement = new Gson().fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonElement.class);
            JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "strings");

            for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
                String string = ILLEGAL_CHARACTERS_PATTERN.matcher(JsonUtils.asString(entry.getValue(), entry.getKey())).replaceAll("%$1s");
                this.translations.put(entry.getKey(), string);
            }

            this.loadTime = Utils.getTimeMillis();
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't read strings from /assets/minecraft/lang/en_us.json", exception);
        }
    }

    public static Language getInstance() {
        return INSTANCE;
    }

    @Environment(EnvType.CLIENT)
    public static synchronized void setTranslations(Map<String, String> map) {
        INSTANCE.translations.clear();
        INSTANCE.translations.putAll(map);
        INSTANCE.loadTime = Utils.getTimeMillis();
    }

    public synchronized String translate(String string) {
        return this.translateKey(string);
    }

    private String translateKey(String string) {
        String string2 = this.translations.get(string);
        return string2 == null ? string : string2;
    }

    public synchronized boolean contains(String string) {
        return this.translations.containsKey(string);
    }

    public long getLoadTime() {
        return this.loadTime;
    }
}

