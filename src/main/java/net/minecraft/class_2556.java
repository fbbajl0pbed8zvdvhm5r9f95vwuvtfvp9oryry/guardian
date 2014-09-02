package net.minecraft;

import java.util.Collections;
import java.util.Iterator;
import net.minecraft.util.CollectionBuilders;

class class_2556 implements Iterable {
    private final Class field_11447;
    private final Iterable[] field_11448;

    private class_2556(Class var1, Iterable[] var2) {
        this.field_11447 = var1;
        this.field_11448 = var2;
    }

    @Override
    public Iterator iterator() {
        return this.field_11448.length <= 0
            ? Collections.singletonList(CollectionBuilders.method_10514(this.field_11447, 0)).iterator()
            : new class_2557(this.field_11447, this.field_11448, null);
    }
}

