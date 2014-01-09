package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import gnu.trove.map.hash.TIntIntHashMap;
import java.util.Iterator;
import java.util.List;

public class CrudeIncrementalIntIdentityHashMap implements IdObjectIterable {
    private TIntIntHashMap ids = new TIntIntHashMap(256, 0.5F, -1, -1);
    private List values = Lists.newArrayList();

    public void put(Object var1, int var2) {
        this.ids.put(System.identityHashCode(var1), var2);

        while (this.values.size() <= var2) {
            this.values.add(null);
        }

        this.values.set(var2, var1);
    }

    public int getId(Object var1) {
        return this.ids.get(System.identityHashCode(var1));
    }

    public Object get(int var1) {
        return var1 >= 0 && var1 < this.values.size() ? this.values.get(var1) : null;
    }

    @Override
    public Iterator iterator() {
        return Iterators.filter(this.values.iterator(), Predicates.notNull());
    }

    public boolean containsId(int var1) {
        return this.get(var1) != null;
    }
}

