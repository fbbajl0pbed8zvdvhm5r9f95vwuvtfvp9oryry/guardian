package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.resource.pack.metadata.PackMetadataSection;
import net.minecraft.text.Text;
import net.minecraft.util.JsonUtils;

public class PackMetadataSerializer implements ResourceMetadataSerializer<PackMetadataSection> {
    public PackMetadataSection deserialize(JsonObject jsonObject) {
        Text text = Text.Serializer.fromJsonTree(jsonObject.get("description"));
        if (text == null) {
            throw new JsonParseException("Invalid/missing description!");
        }

        int i = JsonUtils.getInteger(jsonObject, "pack_format");
        return new PackMetadataSection(text, i);
    }

    @Override
    public String getName() {
        return "pack";
    }
}

