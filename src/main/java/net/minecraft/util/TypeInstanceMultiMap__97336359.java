package net.minecraft.util;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;

class TypeInstanceMultiMap__97336359 extends AbstractIterator {
    TypeInstanceMultiMap__97336359(TypeInstanceMultiMap var1, Iterator var2) {
        this.f_42623029 = var1;
        this.f_65614750 = var2;
    }

    @Override
    protected Object computeNext() {
        return !this.f_65614750.hasNext() ? this.endOfData() : this.f_65614750.next();
    }
}

