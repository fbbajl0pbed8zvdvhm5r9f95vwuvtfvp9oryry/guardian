package net.minecraft.util;

import com.google.common.base.Predicates;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import javax.annotation.Nullable;

public class Id2ObjectBiMap<T> implements IdObjectIterable<T> {
    private int nextId;
    private final IdentityHashMap<T, Integer> ids;
    private final List<T> values;

    public Id2ObjectBiMap() {
        this(512);
    }

    public Id2ObjectBiMap(int i) {
        this.values = Lists.newArrayListWithExpectedSize(i);
        this.ids = new IdentityHashMap<>(i);
    }

    public void put(T object, int i) {
        this.ids.put(object, i);

        while (this.values.size() <= i) {
            this.values.add(null);
        }

        this.values.set(i, object);
        if (this.nextId <= i) {
            this.nextId = i + 1;
        }
    }

    public void put(T object) {
        this.put(object, this.nextId);
    }

    public int getId(T object) {
        Integer integer = this.ids.get(object);
        return integer == null ? -1 : integer;
    }

    @Nullable
    @Override
    public final T get(int i) {
        return i >= 0 && i < this.values.size() ? this.values.get(i) : null;
    }

    @Override
    public Iterator<T> iterator() {
        return Iterators.filter(this.values.iterator(), Predicates.notNull());
    }

    public int size() {
        return this.ids.size();
    }
}

