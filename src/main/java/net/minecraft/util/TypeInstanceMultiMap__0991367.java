package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.List;

class TypeInstanceMultiMap__0991367 implements Iterable {
    TypeInstanceMultiMap__0991367(TypeInstanceMultiMap var1, Class var2) {
        this.f_0803954 = var1;
        this.f_5643197 = var2;
    }

    @Override
    public Iterator iterator() {
        List var1 = (List)TypeInstanceMultiMap.m_0794911(this.f_0803954).get(this.f_0803954.findOrThrow(this.f_5643197));
        if (var1 == null) {
            return Iterators.emptyIterator();
        }

        Iterator var2 = var1.iterator();
        return Iterators.filter(var2, this.f_5643197);
    }
}

