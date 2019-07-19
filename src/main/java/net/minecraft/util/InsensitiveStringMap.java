package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class InsensitiveStringMap<V> implements Map<String, V> {
    private final Map<String, V> map = Maps.newLinkedHashMap();

    public int size() {
        return this.map.size();
    }

    public boolean isEmpty() {
        return this.map.isEmpty();
    }

    public boolean containsKey(Object object) {
        return this.map.containsKey(object.toString().toLowerCase(Locale.ROOT));
    }

    public boolean containsValue(Object object) {
        return this.map.containsValue(object);
    }

    public V get(Object object) {
        return this.map.get(object.toString().toLowerCase(Locale.ROOT));
    }

    public V put(String string, V object) {
        return this.map.put(string.toLowerCase(Locale.ROOT), object);
    }

    public V remove(Object object) {
        return this.map.remove(object.toString().toLowerCase(Locale.ROOT));
    }

    public void putAll(Map<? extends String, ? extends V> map) {
        Iterator var2 = map.entrySet().iterator();

        while(var2.hasNext()) {
            Map.Entry<? extends String, ? extends V> entry = (Map.Entry)var2.next();
            this.put((String)entry.getKey(), entry.getValue());
        }

    }

    public void clear() {
        this.map.clear();
    }

    public Set<String> keySet() {
        return this.map.keySet();
    }

    public Collection<V> values() {
        return this.map.values();
    }

    public Set<Map.Entry<String, V>> entrySet() {
        return this.map.entrySet();
    }
}

