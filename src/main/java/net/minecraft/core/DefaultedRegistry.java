package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

public class DefaultedRegistry<T> extends MappedRegistry<T> {
    /**
     * The key of the default value.
     */
    private final ResourceLocation defaultKey;
    /**
     * The default value for this registry, retrurned in the place of a null value.
     */
    private T defaultValue;

    public DefaultedRegistry(String defaultName, ResourceKey<? extends Registry<T>> registryKey, Lifecycle lifecycle) {
        super(registryKey, lifecycle);
        this.defaultKey = new ResourceLocation(defaultName);
    }

    @Override
    public <V extends T> V registerMapping(int id, ResourceKey<T> key, V value, Lifecycle lifecycle) {
        if (this.defaultKey.equals(key.location())) {
            this.defaultValue = (T)value;
        }

        return super.registerMapping(id, key, value, lifecycle);
    }

    /**
     * @return the integer ID used to identify the given object
     */
    @Override
    public int getId(@Nullable T value) {
        int i = super.getId(value);
        return i == -1 ? super.getId(this.defaultValue) : i;
    }

    /**
     * @return the name used to identify the given object within this registry or {@code null} if the object is not within this registry
     */
    @Nonnull
    @Override
    public ResourceLocation getKey(T value) {
        ResourceLocation resourceLocation = super.getKey(value);
        return resourceLocation == null ? this.defaultKey : resourceLocation;
    }

    @Nonnull
    @Override
    public T get(@Nullable ResourceLocation name) {
        T object = super.get(name);
        return object == null ? this.defaultValue : object;
    }

    @Override
    public Optional<T> getOptional(@Nullable ResourceLocation name) {
        return Optional.ofNullable(super.get(name));
    }

    @Nonnull
    @Override
    public T byId(int id) {
        T object = super.byId(id);
        return object == null ? this.defaultValue : object;
    }

    @Nonnull
    @Override
    public T getRandom(Random random) {
        T object = super.getRandom(random);
        return object == null ? this.defaultValue : object;
    }

    public ResourceLocation getDefaultKey() {
        return this.defaultKey;
    }
}

