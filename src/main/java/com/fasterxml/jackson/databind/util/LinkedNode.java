package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LinkedNode<T> {
    final T _value;
    final LinkedNode<T> _next;

    public LinkedNode(T var1, LinkedNode<T> var2) {
        this._value = (T)var1;
        this._next = var2;
    }

    public LinkedNode<T> next() {
        return this._next;
    }

    public T value() {
        return this._value;
    }

    public static <ST> boolean contains(LinkedNode<ST> var0, ST var1) {
        while (var0 != null) {
            if (var0.value() == var1) {
                return true;
            }

            var0 = var0.next();
        }

        return false;
    }
}

