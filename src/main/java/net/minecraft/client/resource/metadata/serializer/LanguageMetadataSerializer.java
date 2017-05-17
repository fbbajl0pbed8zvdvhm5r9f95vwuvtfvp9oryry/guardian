package net.minecraft.client.resource.metadata.serializer;

import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.metadata.LanguageMetadata;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class LanguageMetadataSerializer extends AbstractResourceMetadataSerializer<LanguageMetadata> {
    public LanguageMetadata deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Set<Language> set = Sets.newHashSet();

        for (Entry<String, JsonElement> entry : jsonObject.entrySet()) {
            String string = entry.getKey();
            if (string.length() > 16) {
                throw new JsonParseException("Invalid language->'" + string + "': language code must not be more than " + 16 + " characters long");
            }

            JsonObject jsonObject2 = JsonUtils.asJsonObject(entry.getValue(), "language");
            String string2 = JsonUtils.getString(jsonObject2, "region");
            String string3 = JsonUtils.getString(jsonObject2, "name");
            boolean bl = JsonUtils.getBooleanOrDefault(jsonObject2, "bidirectional", false);
            if (string2.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + string + "'->region: empty value");
            }

            if (string3.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + string + "'->name: empty value");
            }

            if (!set.add(new Language(string, string2, string3, bl))) {
                throw new JsonParseException("Duplicate language->'" + string + "' defined");
            }
        }

        return new LanguageMetadata(set);
    }

    @Override
    public String getName() {
        return "language";
    }
}

