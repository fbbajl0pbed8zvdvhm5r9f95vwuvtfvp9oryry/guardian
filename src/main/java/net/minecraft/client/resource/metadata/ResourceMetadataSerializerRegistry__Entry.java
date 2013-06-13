package net.minecraft.client.resource.metadata;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;

@Environment(EnvType.CLIENT)
class ResourceMetadataSerializerRegistry__Entry {
    final ResourceMetadataSerializer metadataSerializer;
    final Class metadataType;

    private ResourceMetadataSerializerRegistry__Entry(ResourceMetadataSerializerRegistry var1, ResourceMetadataSerializer var2, Class var3) {
        this.metadataSerializers = var1;
        this.metadataSerializer = var2;
        this.metadataType = var3;
    }
}

