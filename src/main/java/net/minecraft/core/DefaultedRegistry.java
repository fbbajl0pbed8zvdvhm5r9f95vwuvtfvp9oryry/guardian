package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.Optional;
import java.util.function.Function;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

public class DefaultedRegistry<T> extends MappedRegistry<T> {
    /**
     * The key of the default value.
     */
    private final ResourceLocation defaultKey;
    /**
     * The default value for this registry, returned in the place of a null value.
     */
    private Holder<T> defaultValue;

    public DefaultedRegistry(
        String defaultName,
        ResourceKey<? extends Registry<T>> key,
        Lifecycle elementsLifecycle,
        @Nullable Function<T, Holder.Reference<T>> customHolderProvider
    ) {
        super(key, elementsLifecycle, customHolderProvider);
        this.defaultKey = new ResourceLocation(defaultName);
    }

    @Override
    public Holder<T> registerMapping(int id, ResourceKey<T> key, T value, Lifecycle lifecycle) {
        Holder<T> holder = super.registerMapping(id, key, value, lifecycle);
        if (this.defaultKey.equals(key.location())) {
            this.defaultValue = holder;
        }

        return holder;
    }

    /**
     * @return the integer ID used to identify the given object
     */
    @Override
    public int getId(@Nullable T value) {
        int i = super.getId(value);
        return i == -1 ? super.getId(this.defaultValue.value()) : i;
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
        return object == null ? this.defaultValue.value() : object;
    }

    @Override
    public Optional<T> getOptional(@Nullable ResourceLocation name) {
        return Optional.ofNullable(super.get(name));
    }

    @Nonnull
    @Override
    public T byId(int id) {
        T object = super.byId(id);
        return object == null ? this.defaultValue.value() : object;
    }

    @Override
    public Optional<Holder<T>> getRandom(RandomSource random) {
        return super.getRandom(random).or(() -> Optional.of(this.defaultValue));
    }

    public ResourceLocation getDefaultKey() {
        return this.defaultKey;
    }
}

