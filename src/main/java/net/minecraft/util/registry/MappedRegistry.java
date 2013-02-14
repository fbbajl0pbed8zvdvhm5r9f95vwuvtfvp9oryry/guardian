package net.minecraft.util.registry;

import java.util.HashMap;
import java.util.Map;

public class MappedRegistry<K, V> implements Registry<K, V> {
    protected final Map<K, V> entries = new HashMap<>();

    @Override
    public V get(K var1) {
        return this.entries.get(var1);
    }

    @Override
    public void put(K var1, V var2) {
        this.entries.put((K)var1, (V)var2);
    }
}

