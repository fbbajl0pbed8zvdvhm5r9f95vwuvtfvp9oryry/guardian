package net.minecraft.client.resource.metadata.serializer;

import com.google.common.collect.Lists;
import com.google.gson.JsonArray;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class TextureMetadataSerializer extends AbstractResourceMetadataSerializer<TextureMetadata> {
    public TextureMetadata deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "blur", false);
        boolean bl2 = JsonUtils.getBooleanOrDefault(jsonObject, "clamp", false);
        List<Integer> list = Lists.newArrayList();
        if (jsonObject.has("mipmaps")) {
            try {
                JsonArray jsonArray = jsonObject.getAsJsonArray("mipmaps");

                for (int i = 0; i < jsonArray.size(); i++) {
                    JsonElement jsonElement2 = jsonArray.get(i);
                    if (jsonElement2.isJsonPrimitive()) {
                        try {
                            list.add(jsonElement2.getAsInt());
                        } catch (NumberFormatException numberFormatException) {
                            throw new JsonParseException("Invalid texture->mipmap->" + i + ": expected number, was " + jsonElement2, numberFormatException);
                        }
                    } else if (jsonElement2.isJsonObject()) {
                        throw new JsonParseException("Invalid texture->mipmap->" + i + ": expected number, was " + jsonElement2);
                    }
                }
            } catch (ClassCastException classCastException) {
                throw new JsonParseException("Invalid texture->mipmaps: expected array, was " + jsonObject.get("mipmaps"), classCastException);
            }
        }

        return new TextureMetadata(bl, bl2, list);
    }

    @Override
    public String getName() {
        return "texture";
    }
}

