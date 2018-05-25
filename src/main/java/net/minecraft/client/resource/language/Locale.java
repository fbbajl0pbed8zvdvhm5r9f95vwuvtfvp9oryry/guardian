package net.minecraft.client.resource.language;

import com.google.common.collect.Maps;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import net.minecraft.util.JsonUtils;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Locale {
    private static final Gson GSON = new Gson();
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    Map<String, String> translations = Maps.newHashMap();
    private boolean unicode;

    public synchronized void load(ResourceManager resourceManager, List<String> list) {
        this.translations.clear();

        for (String string : list) {
            String string2 = String.format("lang/%s.json", string);

            for (String string3 : resourceManager.getNamespaces()) {
                try {
                    Identifier identifier = new Identifier(string3, string2);
                    this.load(resourceManager.getResources(identifier));
                } catch (FileNotFoundException var9) {
                } catch (Exception exception) {
                    LOGGER.warn("Skipped language file: {}:{} ({})", string3, string2, exception.toString());
                }
            }
        }

        this.checkUnicodeUsage();
    }

    public boolean isUnicode() {
        return this.unicode;
    }

    private void checkUnicodeUsage() {
        this.unicode = false;
        int i = 0;
        int j = 0;

        for (String string : this.translations.values()) {
            int k = string.length();
            j += k;

            for (int l = 0; l < k; l++) {
                if (string.charAt(l) >= 256) {
                    i++;
                }
            }
        }

        float f = (float)i / j;
        this.unicode = f > 0.1;
    }

    private void load(List<Resource> list) {
        for (Resource resource : list) {
            InputStream inputStream = resource.asStream();

            try {
                this.load(inputStream);
            } finally {
                IOUtils.closeQuietly(inputStream);
            }
        }
    }

    private void load(InputStream inputStream) {
        JsonElement jsonElement = GSON.fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonElement.class);
        JsonObject jsonObject = JsonUtils.asJsonObject(jsonElement, "strings");

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String string = ILLEGAL_CHARACTERS_PATTERN.matcher(JsonUtils.asString(entry.getValue(), entry.getKey())).replaceAll("%$1s");
            this.translations.put(entry.getKey(), string);
        }
    }

    private String getTranslationOrKey(String string) {
        String string2 = this.translations.get(string);
        return string2 == null ? string : string2;
    }

    public String translate(String string, Object[] objects) {
        String string2 = this.getTranslationOrKey(string);

        try {
            return String.format(string2, objects);
        } catch (IllegalFormatException illegalFormatException) {
            return "Format error: " + string2;
        }
    }

    public boolean hasTranslation(String string) {
        return this.translations.containsKey(string);
    }
}

