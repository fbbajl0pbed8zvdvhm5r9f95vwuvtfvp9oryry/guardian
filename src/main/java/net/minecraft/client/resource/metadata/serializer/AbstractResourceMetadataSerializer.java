package net.minecraft.client.resource.metadata.serializer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;

@Environment(EnvType.CLIENT)
public abstract class AbstractResourceMetadataSerializer<T extends ResourceMetadataSection> implements ResourceMetadataSerializer<T> {
}

