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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;

public interface ResourceManager extends ResourceProvider {
    Set<String> getNamespaces();

    boolean hasResource(ResourceLocation var1);

    List<Resource> getResources(ResourceLocation var1) throws IOException;

    Collection<ResourceLocation> listResources(String var1, Predicate<String> var2);

    Stream<PackResources> listPacks();

    public static enum Empty implements ResourceManager {
        INSTANCE;

        public Set<String> getNamespaces() {
            return ImmutableSet.of();
        }

        public Resource getResource(ResourceLocation resourceLocation) throws IOException {
            throw new FileNotFoundException(resourceLocation.toString());
        }

        public boolean hasResource(ResourceLocation resourceLocation) {
            return false;
        }

        public List<Resource> getResources(ResourceLocation resourceLocation) {
            return ImmutableList.of();
        }

        public Collection<ResourceLocation> listResources(String string, Predicate<String> predicate) {
            return ImmutableSet.of();
        }

        public Stream<PackResources> listPacks() {
            return Stream.of();
        }
    }
}

