package net.minecraft;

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
import net.minecraft.resource.Resource;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourcePack;
import net.minecraft.util.Identifier;

public enum class_3300$class_5353 implements ResourceManager {
    field_25351;

    @Environment(EnvType.CLIENT)
    @Override
    public Set<String> getAllNamespaces() {
        return ImmutableSet.of();
    }

    @Override
    public Resource getResource(Identifier id) throws IOException {
        throw new FileNotFoundException(id.toString());
    }

    @Override
    public List<Resource> getAllResources(Identifier id) {
        return ImmutableList.of();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean containsResource(Identifier id) {
        return false;
    }

    @Override
    public Collection<Identifier> method_29489(Identifier identifier, Predicate<String> predicate) {
        return ImmutableSet.of();
    }

    @Override
    public Collection<Identifier> findResources(String resourceType, Predicate<String> pathPredicate) {
        return ImmutableSet.of();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Stream<ResourcePack> method_29213() {
        return Stream.of();
    }
}

