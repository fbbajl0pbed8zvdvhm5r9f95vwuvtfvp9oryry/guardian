package net.minecraft.util.registry;

public interface Registry<K, V> {
    V get(K object);

    void put(K object, V object2);
}

