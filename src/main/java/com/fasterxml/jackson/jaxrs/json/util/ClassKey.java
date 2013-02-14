package com.fasterxml.jackson.jaxrs.json.util;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ClassKey implements Comparable<ClassKey> {
    private String _className;
    private Class<?> _class;
    private int _hashCode;

    public ClassKey() {
        this._class = null;
        this._className = null;
        this._hashCode = 0;
    }

    public ClassKey(Class<?> var1) {
        this._class = var1;
        this._className = var1.getName();
        this._hashCode = this._className.hashCode();
    }

    public void reset(Class<?> var1) {
        this._class = var1;
        this._className = var1.getName();
        this._hashCode = this._className.hashCode();
    }

    public int compareTo(ClassKey var1) {
        return this._className.compareTo(var1._className);
    }

    @Override
    public boolean equals(Object var1) {
        if (var1 == this) {
            return true;
        }

        if (var1 == null) {
            return false;
        }

        if (var1.getClass() != this.getClass()) {
            return false;
        }

        ClassKey var2 = (ClassKey)var1;
        return var2._class == this._class;
    }

    @Override
    public int hashCode() {
        return this._hashCode;
    }

    @Override
    public String toString() {
        return this._className;
    }
}

