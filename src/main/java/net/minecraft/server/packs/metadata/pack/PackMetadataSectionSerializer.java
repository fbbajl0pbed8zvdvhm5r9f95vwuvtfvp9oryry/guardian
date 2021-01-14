package net.minecraft.server.packs.metadata.pack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.util.GsonHelper;

public class PackMetadataSectionSerializer implements MetadataSectionSerializer<PackMetadataSection> {
    public PackMetadataSection fromJson(JsonObject json) {
        Component component = Component.Serializer.fromJson(json.get("description"));
        if (component == null) {
            throw new JsonParseException("Invalid/missing description!");
        }

        int i = GsonHelper.getAsInt(json, "pack_format");
        return new PackMetadataSection(component, i);
    }

    /**
     * The name of this section type as it appears in JSON.
     */
    @Override
    public String getMetadataSectionName() {
        return "pack";
    }
}

