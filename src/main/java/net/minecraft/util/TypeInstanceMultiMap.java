package net.minecraft.util;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.Set;
import org.apache.commons.lang3.ClassUtils;
import org.apache.commons.lang3.ClassUtils.Interfaces;

public class TypeInstanceMultiMap extends AbstractSet {
    private final Multimap byType = HashMultimap.create();
    private final Set types = Sets.newIdentityHashSet();
    private final Class baseType;

    public TypeInstanceMultiMap(Class var1) {
        this.baseType = var1;
        this.types.add(var1);
    }

    public void addType(Class var1) {
        for (Object var3 : this.byType.get(this.findOrThrow(var1, false))) {
            if (var1.isAssignableFrom(var3.getClass())) {
                this.byType.put(var1, var3);
            }
        }

        this.types.add(var1);
    }

    protected Class findOrThrow(Class var1, boolean var2) {
        for (Class var4 : ClassUtils.hierarchy(var1, Interfaces.INCLUDE)) {
            if (this.types.contains(var4)) {
                if (var4 == this.baseType && var2) {
                    this.addType(var1);
                }

                return var4;
            }
        }

        throw new IllegalArgumentException("Don't know how to search for " + var1);
    }

    @Override
    public boolean add(Object var1) {
        for (Class var3 : this.types) {
            if (var3.isAssignableFrom(var1.getClass())) {
                this.byType.put(var3, var1);
            }
        }

        return true;
    }

    @Override
    public boolean remove(Object var1) {
        Object var2 = var1;
        boolean var3 = false;

        for (Class var5 : this.types) {
            if (var5.isAssignableFrom(var2.getClass())) {
                var3 |= this.byType.remove(var5, var2);
            }
        }

        return var3;
    }

    public Iterable find(Class var1) {
        return new TypeInstanceMultiMap__59550651(this, var1);
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = this.byType.get(this.baseType).iterator();
        return new TypeInstanceMultiMap__97336359(this, var1);
    }

    @Override
    public int size() {
        return this.byType.get(this.baseType).size();
    }
}

