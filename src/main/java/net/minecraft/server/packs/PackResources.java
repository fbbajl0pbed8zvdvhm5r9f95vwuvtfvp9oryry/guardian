package net.minecraft.server.packs;

import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;

public interface PackResources extends AutoCloseable {
    @Environment(EnvType.CLIENT)
    InputStream getRootResource(String fileName) throws IOException;

    InputStream getResource(PackType type, ResourceLocation location) throws IOException;

    Collection<ResourceLocation> getResources(PackType type, String namespace, String path, int maxDepth, Predicate<String> filter);

    boolean hasResource(PackType type, ResourceLocation location);

    Set<String> getNamespaces(PackType type);

    @Nullable
    <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) throws IOException;

    String getName();

    @Override
    void close();
}

