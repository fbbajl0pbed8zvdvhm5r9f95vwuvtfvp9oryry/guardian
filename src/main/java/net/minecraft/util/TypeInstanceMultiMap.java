package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TypeInstanceMultiMap<T> extends AbstractSet<T> {
    private static final Set<Class<?>> ALL_TYPES = Sets.newHashSet();
    private final Map<Class<?>, List<T>> delegate = Maps.newHashMap();
    private final Set<Class<?>> types = Sets.newIdentityHashSet();
    private final Class<T> baseType;
    private final List<T> instances = Lists.newArrayList();

    public TypeInstanceMultiMap(Class<T> class_) {
        this.baseType = class_;
        this.types.add(class_);
        this.delegate.put(class_, this.instances);

        for (Class<?> class_2 : new ArrayList<>(ALL_TYPES)) {
            this.addType(class_2);
        }
    }

    protected void addType(Class<?> class_) {
        ALL_TYPES.add(class_);

        for (T object : this.instances) {
            if (class_.isAssignableFrom(object.getClass())) {
                this.add(object, class_);
            }
        }

        this.types.add(class_);
    }

    protected Class<?> findOrThrow(Class<?> class_) {
        if (this.baseType.isAssignableFrom(class_)) {
            if (!this.types.contains(class_)) {
                this.addType(class_);
            }

            return class_;
        } else {
            throw new IllegalArgumentException("Don't know how to search for " + class_);
        }
    }

    @Override
    public boolean add(T object) {
        for (Class<?> class_ : this.types) {
            if (class_.isAssignableFrom(object.getClass())) {
                this.add(object, class_);
            }
        }

        return true;
    }

    private void add(T object, Class<?> class_) {
        List<T> list = this.delegate.get(class_);
        if (list == null) {
            this.delegate.put(class_, Lists.newArrayList(object));
        } else {
            list.add(object);
        }
    }

    @Override
    public boolean remove(Object object) {
        T object2 = (T)object;
        boolean bl = false;

        for (Class<?> class_ : this.types) {
            if (class_.isAssignableFrom(object2.getClass())) {
                List<T> list = this.delegate.get(class_);
                if (list != null && list.remove(object2)) {
                    bl = true;
                }
            }
        }

        return bl;
    }

    @Override
    public boolean contains(Object object) {
        return Iterators.contains(this.find(object.getClass()).iterator(), object);
    }

    public <S> Iterable<S> find(final Class<S> class_) {
        return new Iterable<S>() {
            @Override
            public Iterator<S> iterator() {
                List<T> list = TypeInstanceMultiMap.this.delegate.get(TypeInstanceMultiMap.this.findOrThrow(class_));
                if (list == null) {
                    return Collections.emptyIterator();
                }

                Iterator<T> iterator = list.iterator();
                return Iterators.filter(iterator, class_);
            }
        };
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

