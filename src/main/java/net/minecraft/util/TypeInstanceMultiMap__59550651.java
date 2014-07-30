package net.minecraft.util;

import com.google.common.collect.Iterators;
import java.util.Iterator;

class TypeInstanceMultiMap__59550651 implements Iterable {
    TypeInstanceMultiMap__59550651(TypeInstanceMultiMap var1, Class var2) {
        this.f_51094267 = var1;
        this.f_85085896 = var2;
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = TypeInstanceMultiMap.m_82773531(this.f_51094267).get(this.f_51094267.findOrThrow(this.f_85085896, true)).iterator();
        return Iterators.filter(var1, this.f_85085896);
    }
}

