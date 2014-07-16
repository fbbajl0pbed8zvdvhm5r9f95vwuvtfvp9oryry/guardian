package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class CrudeIncrementalIntIdentityHashMap implements IdObjectIterable {
    private final IdentityHashMap ids = new IdentityHashMap(512);
    private final List values = Lists.newArrayList();

    public void put(Object var1, int var2) {
        this.ids.put(var1, var2);

        while (this.values.size() <= var2) {
            this.values.add(null);
        }

        this.values.set(var2, var1);
    }

    public int getId(Object var1) {
        Integer var2 = (Integer)this.ids.get(var1);
        return var2 == null ? -1 : var2;
    }

    public final Object get(int var1) {
        return var1 >= 0 && var1 < this.values.size() ? this.values.get(var1) : null;
    }

    @Override
    public Iterator iterator() {
        return Iterators.filter(this.values.iterator(), Predicates.notNull());
    }
}

