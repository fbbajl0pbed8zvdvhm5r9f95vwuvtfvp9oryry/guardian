package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;

@Environment(EnvType.CLIENT)
public class PackMetadataSerializer extends AbstractResourceMetadataSerializer implements JsonSerializer {
    public ResourcePackMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = this.getStringOrDefault(var4.get("description"), "description", null, 1, Integer.MAX_VALUE);
        int var6 = this.getIntOrDefault(var4.get("pack_format"), "pack_format", null, 1, Integer.MAX_VALUE);
        return new ResourcePackMetadata(var5, var6);
    }

    public JsonElement serialize(ResourcePackMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("pack_format", var1.getFormat());
        var4.addProperty("description", var1.getDescription());
        return var4;
    }

    @Override
    public String getName() {
        return "pack";
    }
}

