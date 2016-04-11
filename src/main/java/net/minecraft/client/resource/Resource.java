package net.minecraft.client.resource;

import java.io.Closeable;
import java.io.InputStream;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface Resource extends Closeable {
    Identifier getLocation();

    InputStream asStream();

    boolean hasMetadata();

    @Nullable
    <T extends ResourceMetadataSection> T getMetadata(String string);

    String getSourceName();
}

