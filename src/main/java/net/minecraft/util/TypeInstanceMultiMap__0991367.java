package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.util.Iterator;

class TypeInstanceMultiMap__0991367 implements Iterable {
    TypeInstanceMultiMap__0991367(TypeInstanceMultiMap var1, Class var2) {
        this.f_0803954 = var1;
        this.f_5643197 = var2;
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = TypeInstanceMultiMap.m_0794911(this.f_0803954).get(this.f_0803954.findOrThrow(this.f_5643197, true)).iterator();
        return Iterators.filter(var1, this.f_5643197);
    }
}

