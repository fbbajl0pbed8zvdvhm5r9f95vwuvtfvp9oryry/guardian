package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.client.resource.metadata.ResourcePackMetadata;

@Environment(EnvType.CLIENT)
public interface ResourcePack {
    InputStream getResource(Identifier identifier);

    boolean hasResource(Identifier identifier);

    List getNamespaces();

    ResourcePackMetadata getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry);

    BufferedImage getIcon();

    String getName();
}

