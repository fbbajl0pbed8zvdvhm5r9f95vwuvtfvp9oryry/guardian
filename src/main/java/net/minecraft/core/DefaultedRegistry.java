package net.minecraft.core;

import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public interface DefaultedRegistry<T> extends Registry<T> {
    @Override
    @NonNull ResourceLocation getKey(T object);

    @Override
    @NonNull T getValue(@Nullable ResourceLocation resourceLocation);

    @Override
    @NonNull T byId(int i);

    ResourceLocation getDefaultKey();
}

