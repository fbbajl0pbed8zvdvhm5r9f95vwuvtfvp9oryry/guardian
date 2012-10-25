package net.minecraft.util.registry;

import java.util.HashMap;
import java.util.Map;

public class MutableRegistry implements Registry {
    protected final Map map = new HashMap();

    @Override
    public Object get(Object var1) {
        return this.map.get(var1);
    }

    @Override
    public void put(Object var1, Object var2) {
        this.map.put(var1, var2);
    }
}

