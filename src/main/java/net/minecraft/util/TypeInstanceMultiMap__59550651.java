package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import java.util.List;

class TypeInstanceMultiMap__59550651 implements Iterable {
    TypeInstanceMultiMap__59550651(TypeInstanceMultiMap var1, Class var2) {
        this.f_51094267 = var1;
        this.f_85085896 = var2;
    }

    @Override
    public Iterator iterator() {
        List var1 = (List)TypeInstanceMultiMap.m_82773531(this.f_51094267).get(this.f_51094267.findOrThrow(this.f_85085896));
        if (var1 == null) {
            return Iterators.emptyIterator();
        }

        Iterator var2 = var1.iterator();
        return Iterators.filter(var2, this.f_85085896);
    }
}

