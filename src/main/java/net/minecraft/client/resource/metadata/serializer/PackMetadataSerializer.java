package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonSerializationContext;
import com.google.gson.JsonSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

@Environment(EnvType.CLIENT)
public class PackMetadataSerializer extends AbstractResourceMetadataSerializer implements JsonSerializer {
    public ResourcePackMetadata deserialize(JsonElement var1, Type var2, JsonDeserializationContext var3) {
        JsonObject var4 = var1.getAsJsonObject();
        Text var5 = var3.deserialize(var4.get("description"), Text.class);
        if (var5 == null) {
            throw new JsonParseException("Invalid/missing description!");
        }

        int var6 = JsonUtils.getInteger(var4, "pack_format");
        return new ResourcePackMetadata(var5, var6);
    }

    public JsonElement serialize(ResourcePackMetadata var1, Type var2, JsonSerializationContext var3) {
        JsonObject var4 = new JsonObject();
        var4.addProperty("pack_format", var1.getFormat());
        var4.add("description", var3.serialize(var1.getDescription()));
        return var4;
    }

    @Override
    public String getName() {
        return "pack";
    }
}

