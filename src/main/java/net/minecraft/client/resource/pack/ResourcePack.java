package net.minecraft.client.resource.pack;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.ResourceMetadataSection;
import net.minecraft.client.resource.metadata.ResourceMetadataSerializerRegistry;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public interface ResourcePack {
    Identifier f_89375607 = new Identifier("pack.mcmeta");

    InputStream getResource(Identifier identifier) throws IOException;

    boolean hasResource(Identifier identifier);

    Set<String> getNamespaces();

    <T extends ResourceMetadataSection> T getMetadataSection(ResourceMetadataSerializerRegistry resourceMetadataSerializerRegistry, String string) throws IOException;

    BufferedImage getIcon() throws IOException;

    String getName();
}

