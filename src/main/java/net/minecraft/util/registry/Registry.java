package net.minecraft.util.registry;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface Registry<K, V> extends Iterable<V> {
    @Nullable
    @Environment(EnvType.CLIENT)
    V get(K object);

    void put(K object, V object2);

    @Environment(EnvType.CLIENT)
    boolean isEmpty();
}

