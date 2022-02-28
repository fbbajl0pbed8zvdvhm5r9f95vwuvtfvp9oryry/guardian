package net.minecraft.util;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.AbstractCollection;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

public class ClassInstanceMultiMap<T> extends AbstractCollection<T> {
    private final Map<Class<?>, List<T>> byClass = Maps.newHashMap();
    private final Class<T> baseClass;
    private final List<T> allInstances = Lists.newArrayList();

    public ClassInstanceMultiMap(Class<T> baseClass) {
        this.baseClass = baseClass;
        this.byClass.put(baseClass, this.allInstances);
    }

    @Override
    public boolean add(T value) {
        boolean bl = false;

        for (Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(value)) {
                bl |= entry.getValue().add(value);
            }
        }

        return bl;
    }

    @Override
    public boolean remove(Object key) {
        boolean bl = false;

        for (Entry<Class<?>, List<T>> entry : this.byClass.entrySet()) {
            if (entry.getKey().isInstance(key)) {
                List<T> list = entry.getValue();
                bl |= list.remove(key);
            }
        }

        return bl;
    }

    @Override
    public boolean contains(Object key) {
        return this.find(key.getClass()).contains(key);
    }

    public <S> Collection<S> find(Class<S> class_) {
        if (!this.baseClass.isAssignableFrom(class_)) {
            throw new IllegalArgumentException("Don't know how to search for " + class_);
        }

        List<? extends T> list = this.byClass
            .computeIfAbsent(class_, class_x -> this.allInstances.stream().filter(class_x::isInstance).collect(Collectors.toList()));
        return (Collection<S>)Collections.unmodifiableCollection(list);
    }

    @Override
    public Iterator<T> iterator() {
        return this.allInstances.isEmpty() ? Collections.emptyIterator() : Iterators.unmodifiableIterator(this.allInstances.iterator());
    }

    public List<T> getAllInstances() {
        return ImmutableList.copyOf(this.allInstances);
    }

    @Override
    public int size() {
        return this.allInstances.size();
    }
}

