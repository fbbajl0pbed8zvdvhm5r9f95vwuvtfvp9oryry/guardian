package net.minecraft.util;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class LowercaseMap<V> implements Map<String, V> {
    private final Map<String, V> delegate = new LinkedHashMap<>();

    @Override
    public int size() {
        return this.delegate.size();
    }

    @Override
    public boolean isEmpty() {
        return this.delegate.isEmpty();
    }

    @Override
    public boolean containsKey(Object var1) {
        return this.delegate.containsKey(var1.toString().toLowerCase());
    }

    @Override
    public boolean containsValue(Object var1) {
        return this.delegate.containsKey(var1);
    }

    @Override
    public V get(Object var1) {
        return this.delegate.get(var1.toString().toLowerCase());
    }

    public V put(String var1, V var2) {
        return this.delegate.put(var1.toLowerCase(), (V)var2);
    }

    @Override
    public V remove(Object var1) {
        return this.delegate.remove(var1.toString().toLowerCase());
    }

    @Override
    public void putAll(Map<? extends String, ? extends V> var1) {
        for (Entry var3 : var1.entrySet()) {
            this.put((String)var3.getKey(), (V)var3.getValue());
        }
    }

    @Override
    public void clear() {
        this.delegate.clear();
    }

    @Override
    public Set<String> keySet() {
        return this.delegate.keySet();
    }

    @Override
    public Collection<V> values() {
        return this.delegate.values();
    }

    @Override
    public Set<Entry<String, V>> entrySet() {
        return this.delegate.entrySet();
    }
}

