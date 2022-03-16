package net.minecraft.server.packs.resources;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;

public interface ResourceManager extends ResourceProvider {
    Set<String> getNamespaces();

    boolean hasResource(ResourceLocation var1);

    List<ResourceThunk> getResourceStack(ResourceLocation var1) throws IOException;

    Map<ResourceLocation, ResourceThunk> listResources(String var1, Predicate<ResourceLocation> var2);

    Map<ResourceLocation, List<ResourceThunk>> listResourceStacks(String var1, Predicate<ResourceLocation> var2);

    Stream<PackResources> listPacks();

    public static enum Empty implements ResourceManager {
        INSTANCE;

        public Set<String> getNamespaces() {
            return Set.of();
        }

        public Resource getResource(ResourceLocation resourceLocation) throws IOException {
            throw new FileNotFoundException(resourceLocation.toString());
        }

        public boolean hasResource(ResourceLocation resourceLocation) {
            return false;
        }

        public List<ResourceThunk> getResourceStack(ResourceLocation resourceLocation) throws IOException {
            throw new FileNotFoundException(resourceLocation.toString());
        }

        public Map<ResourceLocation, ResourceThunk> listResources(String string, Predicate<ResourceLocation> predicate) {
            return Map.of();
        }

        public Map<ResourceLocation, List<ResourceThunk>> listResourceStacks(String string, Predicate<ResourceLocation> predicate) {
            return Map.of();
        }

        public Stream<PackResources> listPacks() {
            return Stream.of();
        }
    }
}

