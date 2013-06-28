package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.Map;

public class MutableRegistry implements Registry {
    protected final Map map = this.method_6004();

    protected HashMap method_6004() {
        return Maps.newHashMap();
    }

    @Override
    public Object get(Object var1) {
        return this.map.get(var1);
    }

    @Override
    public void put(Object var1, Object var2) {
        this.map.put(var1, var2);
    }
}

