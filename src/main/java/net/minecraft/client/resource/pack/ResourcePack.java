package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;

@Environment(EnvType.CLIENT)
public interface ResourcePack {
    InputStream getResource(Identifier identifier);

    boolean hasResource(Identifier identifier);

    Set getNamespaces();

    ResourceMetadataSection getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string);

    BufferedImage getIcon();

    String getName();
}

