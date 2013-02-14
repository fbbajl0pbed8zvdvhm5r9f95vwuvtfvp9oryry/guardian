package com.fasterxml.jackson.databind.util;

import java.util.Iterator;
import java.util.NoSuchElementException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ArrayBuilders$ArrayIterator<T> implements Iterable<T>, Iterator<T> {
    private final T[] _array;
    private int _index;

    public ArrayBuilders$ArrayIterator(T[] var1) {
        this._array = (T[])var1;
        this._index = 0;
    }

    @Override
    public boolean hasNext() {
        return this._index < this._array.length;
    }

    @Override
    public T next() {
        if (this._index >= this._array.length) {
            throw new NoSuchElementException();
        } else {
            return this._array[this._index++];
        }
    }

    @Override
    public void remove() {
        throw new UnsupportedOperationException();
    }

    @Override
    public Iterator<T> iterator() {
        return this;
    }
}

