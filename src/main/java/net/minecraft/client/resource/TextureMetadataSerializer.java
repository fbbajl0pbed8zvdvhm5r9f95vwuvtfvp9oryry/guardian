package net.minecraft.client.resource;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;

@Environment(EnvType.CLIENT)
public class TextureMetadataSerializer extends ResourceMetadataSerializer {
    public TextureResourceMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        boolean var5 = this.method_5952(var4.get("blur"), "blur", false);
        boolean var6 = this.method_5952(var4.get("clamp"), "clamp", false);
        return new TextureResourceMetadata(var5, var6);
    }

    @Override
    public String getName() {
        return "texture";
    }
}

