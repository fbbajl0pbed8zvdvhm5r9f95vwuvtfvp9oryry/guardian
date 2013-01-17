package com.fasterxml.jackson.databind.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class LinkedNode {
    final Object _value;
    final LinkedNode _next;

    public LinkedNode(Object var1, LinkedNode var2) {
        this._value = var1;
        this._next = var2;
    }

    public LinkedNode next() {
        return this._next;
    }

    public Object value() {
        return this._value;
    }

    public static boolean contains(LinkedNode var0, Object var1) {
        while (var0 != null) {
            if (var0.value() == var1) {
                return true;
            }

            var0 = var0.next();
        }

        return false;
    }
}

