package net.minecraft.util.registry;

import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry<K, V> extends Iterable<V> {
    @Nullable
    @Environment(EnvType.CLIENT)
    V get(K key);

    void put(K key, V value);

    @Environment(EnvType.CLIENT)
    Set<K> getKeySet();
}

