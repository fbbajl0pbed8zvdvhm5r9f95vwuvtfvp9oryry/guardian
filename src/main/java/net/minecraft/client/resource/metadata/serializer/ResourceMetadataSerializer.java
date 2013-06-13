package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface ResourceMetadataSerializer extends JsonDeserializer {
    String getName();
}

