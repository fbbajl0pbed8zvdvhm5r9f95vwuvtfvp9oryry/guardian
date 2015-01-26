package net.minecraft.util.registry;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry<K, V> extends Iterable<V> {
    @Environment(EnvType.CLIENT)
    V get(K key);

    @Environment(EnvType.CLIENT)
    void put(K key, V value);
}

