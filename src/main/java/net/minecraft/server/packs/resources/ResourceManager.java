package net.minecraft.server.packs.resources;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.Pack;

public interface ResourceManager {
    @Environment(EnvType.CLIENT)
    Set<String> getNamespaces();

    Resource getResource(ResourceLocation var1) throws IOException;

    List<Resource> getResources(ResourceLocation var1) throws IOException;

    @Environment(EnvType.CLIENT)
    boolean hasResource(ResourceLocation var1);

    Collection<ResourceLocation> listResources(String var1, Predicate<String> var2);

    @Environment(EnvType.CLIENT)
    Stream<Pack> listPacks();
}

