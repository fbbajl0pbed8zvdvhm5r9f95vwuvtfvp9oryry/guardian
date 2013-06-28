package net.minecraft.resource;

import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.ResourceMetadataProvider;
import net.minecraft.util.Identifier;
import net.minecraft.util.MetadataSerializer;

@Environment(EnvType.CLIENT)
public interface ResourcePack {
    InputStream open(Identifier id);

    boolean contains(Identifier id);

    Set getNamespaces();

    ResourceMetadataProvider parseMetadata(MetadataSerializer serializer, String key);

    BufferedImage getIcon();

    String getName();
}

