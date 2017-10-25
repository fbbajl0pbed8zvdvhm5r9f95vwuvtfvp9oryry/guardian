package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonObject;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureMetadata;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class TextureMetadataSerializer implements ResourceMetadataSerializer<TextureMetadata> {
    public TextureMetadata deserialize(JsonObject jsonObject) {
        boolean bl = JsonUtils.getBooleanOrDefault(jsonObject, "blur", false);
        boolean bl2 = JsonUtils.getBooleanOrDefault(jsonObject, "clamp", false);
        return new TextureMetadata(bl, bl2);
    }

    @Override
    public String getName() {
        return "texture";
    }
}

