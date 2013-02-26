package net.minecraft.util.registry;

import java.util.HashMap;
import java.util.Map;

public class MappedRegistry implements Registry {
    protected final Map entries = new HashMap();

    @Override
    public Object get(Object var1) {
        return this.entries.get(var1);
    }

    @Override
    public void put(Object var1, Object var2) {
        this.entries.put(var1, var2);
    }
}

