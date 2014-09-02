package net.minecraft;

import com.google.common.collect.AbstractIterator;
import java.util.Iterator;
import net.minecraft.util.TypeFilterableList;

class class_4986 extends AbstractIterator {
    class_4986(TypeFilterableList var1, Iterator var2) {
        this.field_22404 = var1;
        this.field_22403 = var2;
    }

    @Override
    protected Object computeNext() {
        return !this.field_22403.hasNext() ? this.endOfData() : this.field_22403.next();
    }
}

