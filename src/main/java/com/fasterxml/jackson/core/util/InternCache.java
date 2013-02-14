package com.fasterxml.jackson.core.util;

import java.util.LinkedHashMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class InternCache extends LinkedHashMap<String, String> {
    private static final int MAX_ENTRIES = 100;
    public static final InternCache instance = new InternCache();

    private InternCache() {
        super(100, 0.8F, true);
    }

    @Override
    protected boolean removeEldestEntry(Entry<String, String> var1) {
        return this.size() > 100;
    }

    public synchronized String intern(String var1) {
        String var2 = this.get(var1);
        if (var2 == null) {
            var2 = var1.intern();
            this.put(var2, var2);
        }

        return var2;
    }
}

