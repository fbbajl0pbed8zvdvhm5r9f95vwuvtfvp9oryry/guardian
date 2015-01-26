package net.minecraft.util;

import com.google.common.collect.Maps;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;

public class MapBuilder {
    public static <K, V> Map<K, V> linkedHashMap(Iterable<K> iterable, Iterable<V> iterable2) {
        return map(iterable, iterable2, Maps.newLinkedHashMap());
    }

    public static <K, V> Map<K, V> map(Iterable<K> iterable, Iterable<V> iterable2, Map<K, V> map) {
        Iterator<V> iterator = iterable2.iterator();

        for (K object : iterable) {
            map.put(object, iterator.next());
        }

        if (iterator.hasNext()) {
            throw new NoSuchElementException();
        } else {
            return map;
        }
    }
}

