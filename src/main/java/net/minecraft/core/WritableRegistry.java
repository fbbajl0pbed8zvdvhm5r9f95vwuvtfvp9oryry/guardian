package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import java.util.OptionalInt;
import net.minecraft.resources.ResourceKey;

public abstract class WritableRegistry<T> extends Registry<T> {
    public WritableRegistry(ResourceKey<? extends Registry<T>> resourceKey, Lifecycle lifecycle) {
        super(resourceKey, lifecycle);
    }

    public abstract <V extends T> V registerMapping(int id, ResourceKey<T> key, V value, Lifecycle lifecycle);

    public abstract <V extends T> V register(ResourceKey<T> key, V value, Lifecycle lifecycle);

    public abstract <V extends T> V registerOrOverride(OptionalInt id, ResourceKey<T> key, V value, Lifecycle lifecycle);

    public abstract boolean isEmpty();
}

