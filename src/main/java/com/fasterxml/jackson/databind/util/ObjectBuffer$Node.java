package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class ObjectBuffer$Node {
    final Object[] _data;
    ObjectBuffer$Node _next;

    public ObjectBuffer$Node(Object[] var1) {
        this._data = var1;
    }

    public Object[] getData() {
        return this._data;
    }

    public ObjectBuffer$Node next() {
        return this._next;
    }

    public void linkNext(ObjectBuffer$Node var1) {
        if (this._next != null) {
            throw new IllegalStateException();
        }

        this._next = var1;
    }
}

