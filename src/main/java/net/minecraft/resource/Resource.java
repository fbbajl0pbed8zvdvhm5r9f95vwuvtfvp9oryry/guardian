package net.minecraft.resource;

import java.io.Closeable;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;

public interface Resource extends Closeable {
    @Environment(EnvType.CLIENT)
    Identifier getLocation();

    InputStream asStream();

    @Environment(EnvType.CLIENT)
    boolean hasMetadata();

    @Nullable
    @Environment(EnvType.CLIENT)
    <T> T getMetadata(ResourceMetadataSerializer<T> resourceMetadataSerializer);

    @Environment(EnvType.CLIENT)
    String getSourceName();
}

