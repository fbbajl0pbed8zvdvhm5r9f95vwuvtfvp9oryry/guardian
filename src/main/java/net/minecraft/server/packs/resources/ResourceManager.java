package net.minecraft.server.packs.resources;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;

public interface ResourceManager {
    @Environment(EnvType.CLIENT)
    Set<String> getNamespaces();

    Resource getResource(ResourceLocation var1) throws IOException;

    List<Resource> getResources(ResourceLocation var1) throws IOException;

    @Environment(EnvType.CLIENT)
    boolean hasResource(ResourceLocation var1);

    Collection<ResourceLocation> listResources(ResourceLocation var1, Predicate<String> var2);

    Collection<ResourceLocation> listResources(String var1, Predicate<String> var2);

    @Environment(EnvType.CLIENT)
    Stream<PackResources> listPacks();

    public static enum Empty implements ResourceManager {
        INSTANCE;

        @Environment(EnvType.CLIENT)
        public Set<String> getNamespaces() {
            return ImmutableSet.of();
        }

        public Resource getResource(ResourceLocation resourceLocation) throws IOException {
            throw new FileNotFoundException(resourceLocation.toString());
        }

        public List<Resource> getResources(ResourceLocation resourceLocation) {
            return ImmutableList.of();
        }

        @Environment(EnvType.CLIENT)
        public boolean hasResource(ResourceLocation resourceLocation) {
            return false;
        }

        public Collection<ResourceLocation> listResources(ResourceLocation resourceLocation, Predicate<String> predicate) {
            return ImmutableSet.of();
        }

        public Collection<ResourceLocation> listResources(String string, Predicate<String> predicate) {
            return ImmutableSet.of();
        }

        @Environment(EnvType.CLIENT)
        public Stream<PackResources> listPacks() {
            return Stream.of();
        }
    }
}

