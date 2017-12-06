package net.minecraft.client.resource.language;

import com.google.common.base.Splitter;
import com.google.common.collect.Iterables;
import com.google.common.collect.Maps;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.IllegalFormatException;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resource.Identifier;
import net.minecraft.resource.IdentifierException;
import net.minecraft.resource.Resource;
import net.minecraft.resource.manager.ResourceManager;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class Locale {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Splitter SPLITTER = Splitter.on('=').limit(2);
    private static final Pattern ILLEGAL_CHARACTERS_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d\\.]*[df]");
    Map<String, String> translations = Maps.newHashMap();
    private boolean unicode;

    public synchronized void load(ResourceManager resourceManager, List<String> list) {
        this.translations.clear();

        for (String string : list) {
            String string2 = String.format("lang/%s.lang", string);

            for (String string3 : resourceManager.getNamespaces()) {
                try {
                    this.load(resourceManager.getResources(new Identifier(string3, string2)));
                } catch (IOException var9) {
                } catch (IdentifierException identifierException) {
                    LOGGER.warn("Skipped language file: {}:{}: {}", string3, string2, identifierException.getMessage());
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

    private void load(List<Resource> list) throws IOException {
        for (Resource resource : list) {
            InputStream inputStream = resource.asStream();

            try {
                this.load(inputStream);
            } finally {
                IOUtils.closeQuietly(inputStream);
            }
        }
    }

    private void load(InputStream inputStream) throws IOException {
        for (String string : IOUtils.readLines(inputStream, StandardCharsets.UTF_8)) {
            if (!string.isEmpty() && string.charAt(0) != '#') {
                String[] strings = Iterables.toArray(SPLITTER.split(string), String.class);
                if (strings != null && strings.length == 2) {
                    String string2 = strings[0];
                    String string3 = ILLEGAL_CHARACTERS_PATTERN.matcher(strings[1]).replaceAll("%$1s");
                    this.translations.put(string2, string3);
                }
            }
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

