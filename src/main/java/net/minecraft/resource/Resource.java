package net.minecraft.resource;

import java.io.InputStream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface Resource {
    Identifier getId();

    InputStream getInputStream();

    boolean hasMetadata();

    <T extends ResourceMetadataProvider> T getMetadata(String key);

    String getResourcePackName();
}

