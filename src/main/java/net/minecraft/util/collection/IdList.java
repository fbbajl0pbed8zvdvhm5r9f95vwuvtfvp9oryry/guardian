package net.minecraft.util.collection;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class IdList implements ObjectIdIterable {
    private IdentityHashMap idMap = new IdentityHashMap(512);
    private List list = Lists.newArrayList();

    public void set(Object var1, int var2) {
        this.idMap.put(var1, var2);

        while (this.list.size() <= var2) {
            this.list.add(null);
        }

        this.list.set(var2, var1);
    }

    public int getId(Object var1) {
        Integer var2 = (Integer)this.idMap.get(var1);
        return var2 == null ? -1 : var2;
    }

    public Object fromId(int var1) {
        return var1 >= 0 && var1 < this.list.size() ? this.list.get(var1) : null;
    }

    @Override
    public Iterator iterator() {
        return Iterators.filter(this.list.iterator(), Predicates.notNull());
    }

    public boolean hasId(int var1) {
        return this.fromId(var1) != null;
    }
}

