package net.minecraft.util;

import com.google.common.collect.Iterators;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class TypeInstanceMultiMap extends AbstractSet {
    private static final Set ALL_TYPES = Sets.newHashSet();
    private final Map delegate = Maps.newHashMap();
    private final Set types = Sets.newIdentityHashSet();
    private final Class baseType;
    private final List instances = Lists.newArrayList();

    public TypeInstanceMultiMap(Class var1) {
        this.baseType = var1;
        this.types.add(var1);
        this.delegate.put(var1, this.instances);

        for (Class var3 : ALL_TYPES) {
            this.addType(var3);
        }
    }

    protected void addType(Class var1) {
        ALL_TYPES.add(var1);

        for (Object var3 : this.instances) {
            if (var1.isAssignableFrom(var3.getClass())) {
                this.add(var3, var1);
            }
        }

        this.types.add(var1);
    }

    protected Class findOrThrow(Class var1) {
        if (this.baseType.isAssignableFrom(var1)) {
            if (!this.types.contains(var1)) {
                this.addType(var1);
            }

            return var1;
        } else {
            throw new IllegalArgumentException("Don't know how to search for " + var1);
        }
    }

    @Override
    public boolean add(Object var1) {
        for (Class var3 : this.types) {
            if (var3.isAssignableFrom(var1.getClass())) {
                this.add(var1, var3);
            }
        }

        return true;
    }

    private void add(Object var1, Class var2) {
        List var3 = (List)this.delegate.get(var2);
        if (var3 == null) {
            this.delegate.put(var2, Lists.newArrayList(var1));
        } else {
            var3.add(var1);
        }
    }

    @Override
    public boolean remove(Object var1) {
        Object var2 = var1;
        boolean var3 = false;

        for (Class var5 : this.types) {
            if (var5.isAssignableFrom(var2.getClass())) {
                List var6 = (List)this.delegate.get(var5);
                if (var6 != null && var6.remove(var2)) {
                    var3 = true;
                }
            }
        }

        return var3;
    }

    @Override
    public boolean contains(Object var1) {
        return Iterators.contains(this.find(var1.getClass()).iterator(), var1);
    }

    public Iterable find(Class var1) {
        return new TypeInstanceMultiMap__59550651(this, var1);
    }

    @Override
    public Iterator iterator() {
        return this.instances.isEmpty() ? Iterators.emptyIterator() : Iterators.unmodifiableIterator(this.instances.iterator());
    }

    @Override
    public int size() {
        return this.instances.size();
    }
}

