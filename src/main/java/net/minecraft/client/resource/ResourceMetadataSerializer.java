package net.minecraft.client.resource;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ResourceMetadataSerializer<T extends ResourceMetadataProvider> implements MetadataSerializer<T> {
}

