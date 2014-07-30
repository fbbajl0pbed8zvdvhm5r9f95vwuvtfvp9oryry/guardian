package net.minecraft.util;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;

class TypeInstanceMultiMap__9549422 extends AbstractIterator {
    TypeInstanceMultiMap__9549422(TypeInstanceMultiMap var1, Iterator var2) {
        this.f_3146973 = var1;
        this.f_1787663 = var2;
    }

    @Override
    protected Object computeNext() {
        return !this.f_1787663.hasNext() ? this.endOfData() : this.f_1787663.next();
    }
}

