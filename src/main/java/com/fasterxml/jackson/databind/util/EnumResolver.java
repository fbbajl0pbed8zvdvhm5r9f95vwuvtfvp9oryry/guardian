package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import java.lang.reflect.Method;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumResolver<T extends Enum<T>> {
    protected final Class<T> _enumClass;
    protected final T[] _enums;
    protected final HashMap<String, T> _enumsById;

    protected EnumResolver(Class<T> var1, T[] var2, HashMap<String, T> var3) {
        this._enumClass = var1;
        this._enums = (T[])var2;
        this._enumsById = var3;
    }

    public static <ET extends Enum<ET>> EnumResolver<ET> constructFor(Class<ET> var0, AnnotationIntrospector var1) {
        Enum[] var2 = (Enum[])var0.getEnumConstants();
        if (var2 == null) {
            throw new IllegalArgumentException("No enum constants for class " + var0.getName());
        }

        HashMap var3 = new HashMap();

        for (Enum var7 : var2) {
            var3.put(var1.findEnumValue(var7), var7);
        }

        return new EnumResolver<>(var0, (ET[])var2, var3);
    }

    public static <ET extends Enum<ET>> EnumResolver<ET> constructUsingToString(Class<ET> var0) {
        Enum[] var1 = (Enum[])var0.getEnumConstants();
        HashMap var2 = new HashMap();
        int var3 = var1.length;

        while (--var3 >= 0) {
            Enum var4 = var1[var3];
            var2.put(var4.toString(), var4);
        }

        return new EnumResolver<>(var0, (ET[])var1, var2);
    }

    public static <ET extends Enum<ET>> EnumResolver<ET> constructUsingMethod(Class<ET> var0, Method var1) {
        Enum[] var2 = (Enum[])var0.getEnumConstants();
        HashMap var3 = new HashMap();
        int var4 = var2.length;

        while (--var4 >= 0) {
            Enum var5 = var2[var4];

            try {
                Object var6 = var1.invoke(var5);
                if (var6 != null) {
                    var3.put(var6.toString(), var5);
                }
            } catch (Exception var7) {
                throw new IllegalArgumentException("Failed to access @JsonValue of Enum value " + var5 + ": " + var7.getMessage());
            }
        }

        return new EnumResolver<>(var0, (ET[])var2, var3);
    }

    public static EnumResolver<?> constructUnsafe(Class<?> var0, AnnotationIntrospector var1) {
        Class var2 = var0;
        return constructFor(var2, var1);
    }

    public static EnumResolver<?> constructUnsafeUsingToString(Class<?> var0) {
        Class var1 = var0;
        return constructUsingToString(var1);
    }

    public static EnumResolver<?> constructUnsafeUsingMethod(Class<?> var0, Method var1) {
        Class var2 = var0;
        return constructUsingMethod(var2, var1);
    }

    public T findEnum(String var1) {
        return this._enumsById.get(var1);
    }

    public T getEnum(int var1) {
        return var1 >= 0 && var1 < this._enums.length ? this._enums[var1] : null;
    }

    public Class<T> getEnumClass() {
        return this._enumClass;
    }

    public int lastValidIndex() {
        return this._enums.length - 1;
    }
}

