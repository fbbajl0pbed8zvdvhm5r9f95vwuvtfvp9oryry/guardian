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
import net.minecraft.class_4972;

public class TypeFilterableList extends AbstractSet {
    private static final Set field_11829 = Sets.newHashSet();
    private final Map elementsByType = Maps.newHashMap();
    private final Set field_11831 = Sets.newIdentityHashSet();
    private final Class elementType;
    private final List allElements = Lists.newArrayList();

    public TypeFilterableList(Class var1) {
        this.elementType = var1;
        this.field_11831.add(var1);
        this.elementsByType.put(var1, this.allElements);

        for (Class var3 : field_11829) {
            this.method_10802(var3);
        }
    }

    protected void method_10802(Class var1) {
        field_11829.add(var1);

        for (Object var3 : this.allElements) {
            if (var1.isAssignableFrom(var3.getClass())) {
                this.method_10803(var3, var1);
            }
        }

        this.field_11831.add(var1);
    }

    protected Class method_10805(Class var1) {
        if (this.elementType.isAssignableFrom(var1)) {
            if (!this.field_11831.contains(var1)) {
                this.method_10802(var1);
            }

            return var1;
        } else {
            throw new IllegalArgumentException("Don't know how to search for " + var1);
        }
    }

    @Override
    public boolean add(Object var1) {
        for (Class var3 : this.field_11831) {
            if (var3.isAssignableFrom(var1.getClass())) {
                this.method_10803(var1, var3);
            }
        }

        return true;
    }

    private void method_10803(Object var1, Class var2) {
        List var3 = (List)this.elementsByType.get(var2);
        if (var3 == null) {
            this.elementsByType.put(var2, Lists.newArrayList(var1));
        } else {
            var3.add(var1);
        }
    }

    @Override
    public boolean remove(Object var1) {
        Object var2 = var1;
        boolean var3 = false;

        for (Class var5 : this.field_11831) {
            if (var5.isAssignableFrom(var2.getClass())) {
                List var6 = (List)this.elementsByType.get(var5);
                if (var6 != null && var6.remove(var2)) {
                    var3 = true;
                }
            }
        }

        return var3;
    }

    @Override
    public boolean contains(Object var1) {
        return Iterators.contains(this.method_10806(var1.getClass()).iterator(), var1);
    }

    public Iterable method_10806(Class var1) {
        return new class_4972(this, var1);
    }

    @Override
    public Iterator iterator() {
        return this.allElements.isEmpty() ? Iterators.emptyIterator() : Iterators.unmodifiableIterator(this.allElements.iterator());
    }

    @Override
    public int size() {
        return this.allElements.size();
    }
}

