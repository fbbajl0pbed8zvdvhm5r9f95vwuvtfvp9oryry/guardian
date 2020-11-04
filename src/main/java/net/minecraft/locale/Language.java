package net.minecraft.locale;

import com.google.common.collect.ImmutableList;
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
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.StringDecomposer;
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
        String string = "/assets/minecraft/lang/en_us.json";

        try {
            InputStream inputStream = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json");
            Throwable var4 = null;

            try {
                loadFromJson(inputStream, biConsumer);
            } catch (Throwable var14) {
                var4 = var14;
                throw var14;
            } finally {
                if (inputStream != null) {
                    if (var4 != null) {
                        try {
                            inputStream.close();
                        } catch (Throwable var13) {
                            var4.addSuppressed(var13);
                        }
                    } else {
                        inputStream.close();
                    }
                }

            }
        } catch (JsonParseException | IOException var16) {
            LOGGER.error((String)"Couldn't read strings from {}", (Object)"/assets/minecraft/lang/en_us.json", (Object)var16);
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
            public boolean isDefaultRightToLeft() {
                return false;
            }

            @Environment(EnvType.CLIENT)
            public FormattedCharSequence getVisualOrder(FormattedText formattedText) {
                return (formattedCharSink) -> {
                    return formattedText.visit((style, string) -> {
                        return StringDecomposer.iterateFormatted(string, style, formattedCharSink) ? Optional.empty() : FormattedText.STOP_ITERATION;
                    }, Style.EMPTY).isPresent();
                };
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
    public abstract boolean isDefaultRightToLeft();

    @Environment(EnvType.CLIENT)
    public abstract FormattedCharSequence getVisualOrder(FormattedText var1);

    @Environment(EnvType.CLIENT)
    public List<FormattedCharSequence> getVisualOrder(List<FormattedText> list) {
        Stream var10000 = list.stream();
        Language var10001 = getInstance();
        var10001.getClass();
        return (List)var10000.map(var10001::getVisualOrder).collect(ImmutableList.toImmutableList());
    }
}

