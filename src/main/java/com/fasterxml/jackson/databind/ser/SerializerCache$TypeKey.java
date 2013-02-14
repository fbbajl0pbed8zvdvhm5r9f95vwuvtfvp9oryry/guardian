package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SerializerCache$TypeKey {
    protected int _hashCode;
    protected Class<?> _class;
    protected JavaType _type;
    protected boolean _isTyped;

    public SerializerCache$TypeKey(Class<?> var1, boolean var2) {
        this._class = var1;
        this._type = null;
        this._isTyped = var2;
        this._hashCode = hash(var1, var2);
    }

    public SerializerCache$TypeKey(JavaType var1, boolean var2) {
        this._type = var1;
        this._class = null;
        this._isTyped = var2;
        this._hashCode = hash(var1, var2);
    }

    private static final int hash(Class<?> var0, boolean var1) {
        int var2 = var0.getName().hashCode();
        if (var1) {
            var2++;
        }

        return var2;
    }

    private static final int hash(JavaType var0, boolean var1) {
        int var2 = var0.hashCode() - 1;
        if (var1) {
            var2--;
        }

        return var2;
    }

    public void resetTyped(Class<?> var1) {
        this._type = null;
        this._class = var1;
        this._isTyped = true;
        this._hashCode = hash(var1, true);
    }

    public void resetUntyped(Class<?> var1) {
        this._type = null;
        this._class = var1;
        this._isTyped = false;
        this._hashCode = hash(var1, false);
    }

    public void resetTyped(JavaType var1) {
        this._type = var1;
        this._class = null;
        this._isTyped = true;
        this._hashCode = hash(var1, true);
    }

    public void resetUntyped(JavaType var1) {
        this._type = var1;
        this._class = null;
        this._isTyped = false;
        this._hashCode = hash(var1, false);
    }

    @Override
    public final int hashCode() {
        return this._hashCode;
    }

    @Override
    public final String toString() {
        return this._class != null
            ? "{class: " + this._class.getName() + ", typed? " + this._isTyped + "}"
            : "{type: " + this._type + ", typed? " + this._isTyped + "}";
    }

    @Override
    public final boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        } else {
            SerializerCache$TypeKey var2 = (SerializerCache$TypeKey)var1;
            if (var2._isTyped == this._isTyped) {
                return this._class != null ? var2._class == this._class : this._type.equals(var2._type);
            } else {
                return false;
            }
        }
    }
}

