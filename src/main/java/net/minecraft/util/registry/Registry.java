package net.minecraft.util.registry;

public interface Registry {
    Object get(Object key);

    void put(Object key, Object value);
}

