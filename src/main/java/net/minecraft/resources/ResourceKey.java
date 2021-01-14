package net.minecraft.resources;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.core.Registry;

public class ResourceKey<T> {
    private static final Map<String, ResourceKey<?>> VALUES = Collections.synchronizedMap(Maps.newIdentityHashMap());
    private final ResourceLocation registryName;
    private final ResourceLocation location;

    public static <T> ResourceKey<T> create(ResourceKey<? extends Registry<T>> parent, ResourceLocation location) {
        return create(parent.location, location);
    }

    public static <T> ResourceKey<Registry<T>> createRegistryKey(ResourceLocation location) {
        return create(Registry.ROOT_REGISTRY_NAME, location);
    }

    private static <T> ResourceKey<T> create(ResourceLocation parent, ResourceLocation location) {
        String string = (parent + ":" + location).intern();
        return (ResourceKey<T>)VALUES.computeIfAbsent(string, stringx -> new ResourceKey(parent, location));
    }

    private ResourceKey(ResourceLocation resourceLocation, ResourceLocation resourceLocation2) {
        this.registryName = resourceLocation;
        this.location = resourceLocation2;
    }

    @Override
    public String toString() {
        return "ResourceKey[" + this.registryName + " / " + this.location + ']';
    }

    /**
     * Returns true if the registry represented by the parent key
     */
    public boolean isFor(ResourceKey<? extends Registry<?>> key) {
        return this.registryName.equals(key.location());
    }

    public ResourceLocation location() {
        return this.location;
    }

    public static <T> Function<ResourceLocation, ResourceKey<T>> elementKey(ResourceKey<? extends Registry<T>> parent) {
        return resourceLocation -> create(parent, resourceLocation);
    }
}

