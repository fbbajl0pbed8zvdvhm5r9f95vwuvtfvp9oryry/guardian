package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;

public class CrudeIncrementalIntIdentityHashMap<T> implements IdObjectIterable<T> {
    private final IdentityHashMap<T, Integer> ids;
    private final List<T> values;

    public CrudeIncrementalIntIdentityHashMap() {
        this(512);
    }

    public CrudeIncrementalIntIdentityHashMap(int i) {
        this.values = Lists.newArrayListWithExpectedSize(i);
        this.ids = new IdentityHashMap<>(i);
    }

    public void put(T object, int i) {
        this.ids.put(object, i);

        while (this.values.size() <= i) {
            this.values.add(null);
        }

        this.values.set(i, object);
    }

    public int getId(T object) {
        Integer integer = this.ids.get(object);
        return integer == null ? -1 : integer;
    }

    public final T get(int i) {
        return i >= 0 && i < this.values.size() ? this.values.get(i) : null;
    }

    @Override
    public Iterator<T> iterator() {
        return Iterators.filter(this.values.iterator(), Predicates.notNull());
    }

    public int m_13879724() {
        return this.ids.size();
    }
}

