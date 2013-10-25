package net.minecraft.util.collection;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import gnu.trove.map.hash.TIntIntHashMap;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class IdList implements ObjectIdIterable {
    private TIntIntHashMap field_8397 = new TIntIntHashMap(256, 0.5F, -1, -1);
    private List list = new ArrayList();

    public void set(Object var1, int var2) {
        this.field_8397.put(System.identityHashCode(var1), var2);

        while (this.list.size() <= var2) {
            this.list.add(null);
        }

        this.list.set(var2, var1);
    }

    public int getId(Object var1) {
        return this.field_8397.get(System.identityHashCode(var1));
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

