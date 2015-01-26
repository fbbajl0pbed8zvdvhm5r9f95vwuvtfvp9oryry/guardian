package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;

@Environment(EnvType.CLIENT)
public interface ResourceMetadataSerializer<T extends ResourceMetadataSection> extends JsonDeserializer<T> {
    String getName();
}

