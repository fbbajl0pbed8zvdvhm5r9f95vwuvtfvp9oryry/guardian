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
public class PackMetadataSerializer extends AbstractResourceMetadataSerializer<ResourcePackMetadata> implements JsonSerializer<ResourcePackMetadata> {
    public ResourcePackMetadata deserialize(JsonElement jsonElement, Type type, JsonDeserializationContext jsonDeserializationContext) throws JsonParseException {
        JsonObject jsonObject = jsonElement.getAsJsonObject();
        Text text = jsonDeserializationContext.deserialize(jsonObject.get("description"), Text.class);
        if (text == null) {
            throw new JsonParseException("Invalid/missing description!");
        }

        int i = JsonUtils.getInteger(jsonObject, "pack_format");
        return new ResourcePackMetadata(text, i);
    }

    public JsonElement serialize(ResourcePackMetadata resourcePackMetadata, Type type, JsonSerializationContext jsonSerializationContext) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.addProperty("pack_format", resourcePackMetadata.getFormat());
        jsonObject.add("description", jsonSerializationContext.serialize(resourcePackMetadata.getDescription()));
        return jsonObject;
    }

    @Override
    public String getName() {
        return "pack";
    }
}

