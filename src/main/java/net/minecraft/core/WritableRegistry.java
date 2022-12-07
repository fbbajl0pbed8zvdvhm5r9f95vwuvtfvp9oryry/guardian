package net.minecraft.core;

import com.mojang.serialization.Lifecycle;
import net.minecraft.resources.ResourceKey;

public interface WritableRegistry<T> extends Registry<T> {
    Holder<T> registerMapping(int id, ResourceKey<T> key, T value, Lifecycle lifecycle);

    Holder.Reference<T> register(ResourceKey<T> key, T value, Lifecycle lifecycle);

    boolean isEmpty();

    HolderGetter<T> createRegistrationLookup();
}

