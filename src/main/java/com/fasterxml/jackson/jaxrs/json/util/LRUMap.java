package com.fasterxml.jackson.jaxrs.json.util;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class LRUMap<K, V> extends LinkedHashMap<K, V> {
    protected final int _maxEntries;

    public LRUMap(int var1, int var2) {
        super(var1, 0.8F, true);
        this._maxEntries = var2;
    }

    @Override
    protected boolean removeEldestEntry(Entry<K, V> var1) {
        return this.size() > this._maxEntries;
    }
}

