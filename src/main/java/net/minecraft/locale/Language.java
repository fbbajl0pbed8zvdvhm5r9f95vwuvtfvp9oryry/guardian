package net.minecraft.locale;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableMap.Builder;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;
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
    /**
     * Pattern that matches numeric variable placeholders in a resource string, such as "%d", "%3$d", "%.2f"
     */
    private static final Pattern UNSUPPORTED_FORMAT_PATTERN = Pattern.compile("%(\\d+\\$)?[\\d.]*[df]");
    private static volatile Language instance = loadDefault();

    private static Language loadDefault() {
        Builder<String, String> builder = ImmutableMap.builder();
        BiConsumer<String, String> biConsumer = builder::put;

        try (InputStream inputStream = Language.class.getResourceAsStream("/assets/minecraft/lang/en_us.json")) {
            loadFromJson(inputStream, biConsumer);
        } catch (IOException | JsonParseException exception) {
            LOGGER.error("Couldn't read strings from /assets/minecraft/lang/en_us.json", exception);
        }

        final Map<String, String> map = builder.build();
        return new Language() {
            @Override
            public String getOrDefault(String id) {
                return map.getOrDefault(id, id);
            }

            @Override
            public boolean has(String id) {
                return map.containsKey(id);
            }

            @Environment(EnvType.CLIENT)
            @Override
            public boolean isDefaultRightToLeft() {
                return false;
            }

            @Environment(EnvType.CLIENT)
            @Override
            public FormattedCharSequence getVisualOrder(FormattedText text) {
                return formattedCharSink -> text.visit(
                        (style, string) -> StringDecomposer.iterateFormatted(string, style, formattedCharSink)
                            ? Optional.empty()
                            : FormattedText.STOP_ITERATION,
                        Style.EMPTY
                    )
                    .isPresent();
            }
        };
    }

    public static void loadFromJson(InputStream inputStream, BiConsumer<String, String> biConsumer) {
        JsonObject jsonObject = GSON.fromJson(new InputStreamReader(inputStream, StandardCharsets.UTF_8), JsonObject.class);

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String string = UNSUPPORTED_FORMAT_PATTERN.matcher(GsonHelper.convertToString(entry.getValue(), entry.getKey())).replaceAll("%$1s");
            biConsumer.accept(entry.getKey(), string);
        }
    }

    /**
     * Return the StringTranslate singleton instance
     */
    public static Language getInstance() {
        return instance;
    }

    @Environment(EnvType.CLIENT)
    public static void inject(Language language) {
        instance = language;
    }

    public abstract String getOrDefault(String id);

    public abstract boolean has(String id);

    @Environment(EnvType.CLIENT)
    public abstract boolean isDefaultRightToLeft();

    @Environment(EnvType.CLIENT)
    public abstract FormattedCharSequence getVisualOrder(FormattedText text);

    @Environment(EnvType.CLIENT)
    public List<FormattedCharSequence> getVisualOrder(List<FormattedText> list) {
        return list.stream().map(getInstance()::getVisualOrder).collect(ImmutableList.toImmutableList());
    }
}

