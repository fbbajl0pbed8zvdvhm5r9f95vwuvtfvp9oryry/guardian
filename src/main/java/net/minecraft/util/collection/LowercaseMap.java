package net.minecraft.util.collection;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public class LowercaseMap implements Map {
    private final Map delegate = Maps.newLinkedHashMap();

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
    public Object get(Object var1) {
        return this.delegate.get(var1.toString().toLowerCase());
    }

    public Object put(String var1, Object var2) {
        return this.delegate.put(var1.toLowerCase(), var2);
    }

    @Override
    public Object remove(Object var1) {
        return this.delegate.remove(var1.toString().toLowerCase());
    }

    @Override
    public void putAll(Map var1) {
        for (Entry var3 : var1.entrySet()) {
            this.put((String)var3.getKey(), var3.getValue());
        }
    }

    @Override
    public void clear() {
        this.delegate.clear();
    }

    @Override
    public Set keySet() {
        return this.delegate.keySet();
    }

    @Override
    public Collection values() {
        return this.delegate.values();
    }

    @Override
    public Set entrySet() {
        return this.delegate.entrySet();
    }
}

