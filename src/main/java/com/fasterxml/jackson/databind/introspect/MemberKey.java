package com.fasterxml.jackson.databind.introspect;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MemberKey {
    static final Class<?>[] NO_CLASSES = new Class[0];
    final String _name;
    final Class<?>[] _argTypes;

    public MemberKey(Method var1) {
        this(var1.getName(), var1.getParameterTypes());
    }

    public MemberKey(Constructor<?> var1) {
        this("", var1.getParameterTypes());
    }

    public MemberKey(String var1, Class<?>[] var2) {
        this._name = var1;
        this._argTypes = var2 == null ? NO_CLASSES : var2;
    }

    @Override
    public String toString() {
        return this._name + "(" + this._argTypes.length + "-args)";
    }

    @Override
    public int hashCode() {
        return this._name.hashCode() + this._argTypes.length;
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

        MemberKey var2 = (MemberKey)var1;
        if (!this._name.equals(var2._name)) {
            return false;
        }

        Class[] var3 = var2._argTypes;
        int var4 = this._argTypes.length;
        if (var3.length != var4) {
            return false;
        }

        for (int var5 = 0; var5 < var4; var5++) {
            Class var6 = var3[var5];
            Class var7 = this._argTypes[var5];
            if (var6 != var7 && !var6.isAssignableFrom(var7) && !var7.isAssignableFrom(var6)) {
                return false;
            }
        }

        return true;
    }
}

