package net.minecraft.client.resource;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class PackFormatMetadataSerializer extends ResourceMetadataSerializer implements JsonSerializer {
    public ResourcePackMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        String var5 = this.method_5955(var4.get("description"), "description", null, 1, Integer.MAX_VALUE);
        int var6 = this.method_5954(var4.get("pack_format"), "pack_format", null, 1, Integer.MAX_VALUE);
        return new ResourcePackMetadata(var5, var6);
    }

    public JsonElement serialize(ResourcePackMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("pack_format", var1.getPackFormat());
        var4.addProperty("description", var1.method_5976());
        return var4;
    }

    @Override
    public String getName() {
        return "pack";
    }
}

