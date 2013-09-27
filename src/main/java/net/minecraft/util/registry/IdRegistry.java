package net.minecraft.util.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.CrudeIncrementalIntIdentityHashMap;
import net.minecraft.util.IdObjectIterable;

public class IdRegistry extends MappedRegistry implements IdObjectIterable {
    protected final CrudeIncrementalIntIdentityHashMap ids = new CrudeIncrementalIntIdentityHashMap();
    protected final Map keys = ((BiMap)this.entries).inverse();

    public void register(int var1, String var2, Object var3) {
        this.ids.put(var3, var1);
        this.put(validateKey(var2), var3);
    }

    @Override
    protected Map createMap() {
        return HashBiMap.create();
    }

    public Object get(String var1) {
        return super.get(validateKey(var1));
    }

    public String getKey(Object var1) {
        return (String)this.keys.get(var1);
    }

    public boolean containsKey(String var1) {
        return super.containsKey(validateKey(var1));
    }

    public int getId(Object var1) {
        return this.ids.getId(var1);
    }

    public Object get(int var1) {
        return this.ids.get(var1);
    }

    @Override
    public Iterator iterator() {
        return this.ids.iterator();
    }

    public boolean containsId(int var1) {
        return this.ids.containsId(var1);
    }

    private static String validateKey(String var0) {
        return var0.indexOf(58) == -1 ? "minecraft:" + var0 : var0;
    }
}

