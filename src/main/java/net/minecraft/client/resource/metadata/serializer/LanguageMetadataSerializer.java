package net.minecraft.client.resource.metadata.serializer;

import com.google.common.collect.Sets;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.HashSet;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.Language;
import net.minecraft.client.resource.metadata.LanguageMetadata;

@Environment(EnvType.CLIENT)
public class LanguageMetadataSerializer extends AbstractResourceMetadataSerializer {
    public LanguageMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        HashSet var5 = Sets.newHashSet();

        for (Entry var7 : var4.entrySet()) {
            String var8 = (String)var7.getKey();
            JsonElement var9 = (JsonElement)var7.getValue();
            if (!var9.isJsonObject()) {
                throw new JsonParseException("Invalid language->'" + var8 + "': expected object, was " + var9);
            }

            JsonObject var10 = var9.getAsJsonObject();
            String var11 = this.getStringOrDefault(var10.get("region"), "region", "", 0, Integer.MAX_VALUE);
            String var12 = this.getStringOrDefault(var10.get("name"), "name", "", 0, Integer.MAX_VALUE);
            boolean var13 = this.getBooleanOrDefault(var10.get("bidirectional"), "bidirectional", false);
            if (var11.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + var8 + "'->region: empty value");
            }

            if (var12.isEmpty()) {
                throw new JsonParseException("Invalid language->'" + var8 + "'->name: empty value");
            }

            if (!var5.add(new Language(var8, var11, var12, var13))) {
                throw new JsonParseException("Duplicate language->'" + var8 + "' defined");
            }
        }

        return new LanguageMetadata(var5);
    }

    @Override
    public String getName() {
        return "language";
    }
}

