package net.minecraft.server.packs.metadata.pack;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.metadata.MetadataSectionType;
import net.minecraft.util.GsonHelper;

public class PackMetadataSectionSerializer implements MetadataSectionType<PackMetadataSection> {
    public PackMetadataSection fromJson(JsonObject json) {
        Component component = Component.Serializer.fromJson(json.get("description"));
        if (component == null) {
            throw new JsonParseException("Invalid/missing description!");
        }

        int i = GsonHelper.getAsInt(json, "pack_format");
        return new PackMetadataSection(component, i);
    }

    public JsonObject toJson(PackMetadataSection data) {
        JsonObject jsonObject = new JsonObject();
        jsonObject.add("description", Component.Serializer.toJsonTree(data.getDescription()));
        jsonObject.addProperty("pack_format", data.getPackFormat());
        return jsonObject;
    }

    /**
     * The name of this section type as it appears in JSON.
     */
    @Override
    public String getMetadataSectionName() {
        return "pack";
    }
}

