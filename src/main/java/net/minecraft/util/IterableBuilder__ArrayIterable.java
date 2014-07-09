package net.minecraft.util;

import java.util.Collections;
import java.util.Iterator;

class IterableBuilder__ArrayIterable implements Iterable {
    private final Class type;
    private final Iterable[] iterables;

    private IterableBuilder__ArrayIterable(Class var1, Iterable[] var2) {
        this.type = var1;
        this.iterables = var2;
    }

    @Override
    public Iterator iterator() {
        return this.iterables.length <= 0
            ? Collections.singletonList(IterableBuilder.m_01452803(this.type, 0)).iterator()
            : new IterableBuilder__ArrayIterable__ArrayIterator(this.type, this.iterables, null);
    }
}

