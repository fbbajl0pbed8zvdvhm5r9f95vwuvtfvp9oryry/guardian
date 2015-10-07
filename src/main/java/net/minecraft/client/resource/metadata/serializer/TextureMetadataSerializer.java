package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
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
        return new TextureMetadata(bl, bl2);
    }

    @Override
    public String getName() {
        return "texture";
    }
}

