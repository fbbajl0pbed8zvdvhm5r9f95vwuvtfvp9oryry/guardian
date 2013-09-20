package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

public class MappedRegistry implements Registry {
    protected final Map entries = this.createMap();

    protected HashMap createMap() {
        return Maps.newHashMap();
    }

    @Override
    public Object get(Object var1) {
        return this.entries.get(var1);
    }

    @Override
    public void put(Object var1, Object var2) {
        if (this.entries.containsKey(var1)) {
            System.out.println("Adding: " + var1 + " again :(");
        }

        this.entries.put(var1, var2);
    }

    public Set keySet() {
        return Collections.unmodifiableSet(this.entries.keySet());
    }

    public boolean containsKey(Object var1) {
        return this.entries.containsKey(var1);
    }
}

