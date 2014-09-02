package net.minecraft;

import com.google.common.collect.Iterators;
import java.util.Iterator;
import net.minecraft.util.TypeFilterableList;

class class_4972 implements Iterable {
    class_4972(TypeFilterableList var1, Class var2) {
        this.field_11835 = var1;
        this.field_11834 = var2;
    }

    @Override
    public Iterator iterator() {
        Iterator var1 = TypeFilterableList.method_10804(this.field_11835).get(this.field_11835.method_10805(this.field_11834, true)).iterator();
        return Iterators.filter(var1, this.field_11834);
    }
}

