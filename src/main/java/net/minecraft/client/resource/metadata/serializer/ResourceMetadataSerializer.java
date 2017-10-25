package net.minecraft.client.resource.metadata.serializer;

import com.google.gson.JsonObject;

public interface ResourceMetadataSerializer<T> {
    String getName();

    T deserialize(JsonObject jsonObject);
}

