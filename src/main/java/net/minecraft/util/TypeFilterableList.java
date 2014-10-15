package net.minecraft.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Set;
import net.minecraft.class_4972;
import net.minecraft.class_4986;

public class TypeFilterableList extends AbstractSet {
    private static final Set field_11829 = Sets.newHashSet();
    private final Multimap field_11830 = HashMultimap.create();
    private final Set field_11831 = Sets.newIdentityHashSet();
    private final Class elementType;

    public TypeFilterableList(Class var1) {
        this.elementType = var1;
        this.field_11831.add(var1);

        for (Class var3 : field_11829) {
            this.method_10802(var3);
        }
    }

    public void method_10802(Class var1) {
        field_11829.add(var1);

        for (Object var3 : this.field_11830.get(this.elementType)) {
            if (var1.isAssignableFrom(var3.getClass())) {
                this.field_11830.put(var1, var3);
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
                this.field_11830.put(var3, var1);
            }
        }

        return true;
    }

    @Override
    public boolean remove(Object var1) {
        Object var2 = var1;
        boolean var3 = false;

        for (Class var5 : this.field_11831) {
            if (var5.isAssignableFrom(var2.getClass())) {
                var3 |= this.field_11830.remove(var5, var2);
            }
        }

        return var3;
    }

    public Iterable method_10806(Class var1) {
        return new class_4972(this, var1);
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = this.field_11830.get(this.elementType).iterator();
        return new class_4986(this, var1);
    }

    @Override
    public int size() {
        return this.field_11830.get(this.elementType).size();
    }
}

