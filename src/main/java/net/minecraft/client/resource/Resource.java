package net.minecraft.client.resource;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;

@Environment(EnvType.CLIENT)
public interface Resource {
    Identifier getLocation();

    InputStream asStream();

    boolean hasMetadata();

    ResourceMetadataSection getMetadata(String string);

    String getSourceName();
}

