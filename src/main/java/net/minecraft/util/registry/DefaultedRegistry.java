package net.minecraft.util.registry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class DefaultedRegistry<K, V> extends MappedRegistry<K, V> {
    private final V defaultValue;

    public DefaultedRegistry(V object) {
        this.defaultValue = object;
    }

    @Nonnull
    @Override
    public V get(@Nullable K object) {
        V object2 = super.get(object);
        return object2 == null ? this.defaultValue : object2;
    }
}

