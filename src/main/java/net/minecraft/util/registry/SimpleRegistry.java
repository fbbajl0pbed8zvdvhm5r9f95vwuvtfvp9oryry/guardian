package net.minecraft.util.registry;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.util.collection.IdList;
import net.minecraft.util.collection.ObjectIdIterable;

public class SimpleRegistry extends MutableRegistry implements ObjectIdIterable {
    protected final IdList ids = new IdList();
    protected final Map objects = ((BiMap)this.map).inverse();

    public void add(int var1, String var2, Object var3) {
        this.ids.set(var3, var1);
        this.put(addPrefix(var2), var3);
    }

    @Override
    protected Map createMap() {
        return HashBiMap.create();
    }

    public Object get(String var1) {
        return super.get(addPrefix(var1));
    }

    public String getId(Object var1) {
        return (String)this.objects.get(var1);
    }

    public boolean containsKey(String var1) {
        return super.containsKey(addPrefix(var1));
    }

    public int getRawId(Object var1) {
        return this.ids.getId(var1);
    }

    public Object getByRawId(int var1) {
        return this.ids.fromId(var1);
    }

    @Override
    public Iterator iterator() {
        return this.ids.iterator();
    }

    public boolean hasId(int var1) {
        return this.ids.hasId(var1);
    }

    private static String addPrefix(String var0) {
        return var0.indexOf(58) == -1 ? "minecraft:" + var0 : var0;
    }
}

