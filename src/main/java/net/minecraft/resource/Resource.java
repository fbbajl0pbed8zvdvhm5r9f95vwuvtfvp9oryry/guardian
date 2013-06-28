package net.minecraft.resource;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;

@Environment(EnvType.CLIENT)
public interface Resource {
    InputStream getInputStream();

    boolean hasMetadata();

    ResourceMetadataProvider getMetadata(String key);
}

