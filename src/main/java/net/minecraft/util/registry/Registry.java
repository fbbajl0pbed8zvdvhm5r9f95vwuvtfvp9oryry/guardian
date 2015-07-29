package net.minecraft.util.registry;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry<K, V> extends Iterable<V> {
    @Environment(EnvType.CLIENT)
    V get(K object);

    void put(K object, V object2);

    @Environment(EnvType.CLIENT)
    Set<K> keySet();
}

