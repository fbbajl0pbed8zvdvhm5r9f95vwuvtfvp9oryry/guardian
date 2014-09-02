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

    public void add(int var1, Object var2, Object var3) {
        this.ids.set(var3, var1);
        this.put(var2, var3);
    }

    @Override
    protected Map createMap() {
        return HashBiMap.create();
    }

    @Override
    public Object get(Object var1) {
        return super.get(var1);
    }

    public Object getIdentifier(Object var1) {
        return this.objects.get(var1);
    }

    @Override
    public boolean containsKey(Object var1) {
        return super.containsKey(var1);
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
}

