package net.minecraft.locale;

import com.google.common.collect.ImmutableMap;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.GsonHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class Language {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final Gson GSON = new Gson();
    private static final Pattern UNSUPPORTED_FORMAT_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");
    private static volatile Language instance = loadDefault();

    private static Language loadDefault() {
        ImmutableMap.Builder<String, String> builder = ImmutableMap.builder();
        BiConsumer<String, String> biConsumer = builder::put;

        try {
            InputStream inputStream = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json");
            Throwable var3 = null;

            try {
                loadFromJson(inputStream, biConsumer);
            } catch (Throwable var13) {
                var3 = var13;
                throw var13;
            } finally {
                if (inputStream != null) {
                    if (var3 != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var12) {
                            var3.addSuppressed(var12);
                        }
                    } else {
                        inputStream.close();
                    }
                }

            }
        } catch (JsonParseException | IOException var15) {
            LOGGER.error((String)"Couldn't read strings from /assets/minecraft/lang/en_us.json", (Throwable)var15);
        }

        final Map<String, String> map = builder.build();
        return new Language() {
            public String getOrDefault(String string) {
                return (String)map.getOrDefault(string, string);
            }

            public boolean has(String string) {
                return map.containsKey(string);
            }

            @Environment(EnvType.CLIENT)
            public boolean requiresReordering() {
                return false;
            }

            public String reorder(String string, boolean bl) {
                return string;
            }
        };
    }

    public static void loadFromJson(InputStream inputStream, BiConsumer<String, String> biConsumer) {
        JsonObject jsonObject = (JsonObject)GSON.fromJson((Reader)(new InputStreamReader(inputStream, StandardCharsets.UTF_8)), (Class)JsonObject.class);
        Iterator var3 = jsonObject.entrySet().iterator();

        while(var3.hasNext()) {
            Map.Entry<String, JsonElement> entry = (Map.Entry)var3.next();
            String string = UNSUPPORTED_FORMAT_PATTERN.matcher(GsonHelper.convertToString((JsonElement)entry.getValue(), (String)entry.getKey())).replaceAll("%$1s");
            biConsumer.accept(entry.getKey(), string);
        }

    }

    public static Language getInstance() {
        return instance;
    }

    @Environment(EnvType.CLIENT)
    public static void inject(Language language) {
        instance = language;
    }

    public abstract String getOrDefault(String var1);

    public abstract boolean has(String var1);

    @Environment(EnvType.CLIENT)
    public abstract boolean requiresReordering();

    public abstract String reorder(String var1, boolean var2);
}

