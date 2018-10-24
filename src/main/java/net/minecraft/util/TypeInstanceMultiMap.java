package net.minecraft.util;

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

public class TypeInstanceMultiMap<T> extends AbstractCollection<T> {
    private final Map<Class<?>, List<T>> delegate = Maps.newHashMap();
    private final Class<T> baseType;
    private final List<T> instances = Lists.newArrayList();

    public TypeInstanceMultiMap(Class<T> class_) {
        this.baseType = class_;
        this.delegate.put(class_, this.instances);
    }

    @Override
    public boolean add(T object) {
        boolean bl = false;

        for (Entry<Class<?>, List<T>> entry : this.delegate.entrySet()) {
            if (entry.getKey().isInstance(object)) {
                bl |= entry.getValue().add(object);
            }
        }

        return bl;
    }

    @Override
    public boolean remove(Object object) {
        boolean bl = false;

        for (Entry<Class<?>, List<T>> entry : this.delegate.entrySet()) {
            if (entry.getKey().isInstance(object)) {
                List<T> list = entry.getValue();
                bl |= list.remove(object);
            }
        }

        return bl;
    }

    @Override
    public boolean contains(Object object) {
        return this.findOrThrow(object.getClass()).contains(object);
    }

    public <S> Collection<S> findOrThrow(Class<S> class_) {
        if (!this.baseType.isAssignableFrom(class_)) {
            throw new IllegalArgumentException("Don't know how to search for " + class_);
        }

        List<T> list = this.delegate.computeIfAbsent(class_, class_x -> this.instances.stream().filter(class_x::isInstance).collect(Collectors.toList()));
        return (Collection<S>)Collections.unmodifiableCollection(list);
    }

    @Override
    public Iterator<T> iterator() {
        return this.instances.isEmpty() ? Collections.emptyIterator() : Iterators.unmodifiableIterator(this.instances.iterator());
    }

    @Override
    public int size() {
        return this.instances.size();
    }
}

