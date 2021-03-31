package net.minecraft.client.resources.metadata.language;

import com.google.common.collect.Sets;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resources.language.LanguageInfo;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;

@Environment(EnvType.CLIENT)
public class LanguageMetadataSectionSerializer implements MetadataSectionSerializer<LanguageMetadataSection> {
    private static final int MAX_LANGUAGE_LENGTH = 16;

    public LanguageMetadataSection fromJson(JsonObject jsonObject) {
        Set<LanguageInfo> set = Sets.newHashSet();
        Iterator var3 = jsonObject.entrySet().iterator();

        String string;
        String string2;
        String string3;
        boolean bl;
        do {
            if (!var3.hasNext()) {
                return new LanguageMetadataSection(set);
            }

            Map.Entry<String, JsonElement> entry = (Map.Entry)var3.next();
            string = (String)entry.getKey();
            if (string.length() > 16) {
                throw new JsonParseException("Invalid language->'" + string + "': language code must not be more than " + 16 + " characters long");
            }

            JsonObject jsonObject2 = GsonHelper.convertToJsonObject((JsonElement)entry.getValue(), "language");
            string2 = GsonHelper.getAsString(jsonObject2, "region");
            string3 = GsonHelper.getAsString(jsonObject2, "name");
            bl = GsonHelper.getAsBoolean(jsonObject2, "bidirectional", false);
            if (string2.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + string + "'->region: empty value");
            }

            if (string3.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + string + "'->name: empty value");
            }
        } while(set.add(new LanguageInfo(string, string2, string3, bl)));

        throw new JsonParseException("Duplicate language->'" + string + "' defined");
    }

    public String getMetadataSectionName() {
        return "language";
    }
}

