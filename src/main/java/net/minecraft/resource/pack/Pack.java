package net.minecraft.resource.pack;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Set;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.metadata.serializer.ResourceMetadataSerializer;
import net.minecraft.resource.Identifier;

public interface Pack extends Closeable {
    @Environment(EnvType.CLIENT)
    InputStream getRootResource(String string) throws IOException;

    InputStream getResource(PackType packType, Identifier identifier) throws IOException;

    Collection<Identifier> findResources(PackType packType, String string, int i, Predicate<String> predicate);

    boolean hasResource(PackType packType, Identifier identifier);

    Set<String> getNamespaces(PackType packType);

    @Nullable
    <T> T getMetadataSection(ResourceMetadataSerializer<T> resourceMetadataSerializer) throws IOException;

    String getName();
}

