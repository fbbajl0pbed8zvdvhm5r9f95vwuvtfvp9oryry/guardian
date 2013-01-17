package com.fasterxml.jackson.databind.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ArrayBuilders {
    ArrayBuilders$BooleanBuilder _booleanBuilder = null;
    ArrayBuilders$ByteBuilder _byteBuilder = null;
    ArrayBuilders$ShortBuilder _shortBuilder = null;
    ArrayBuilders$IntBuilder _intBuilder = null;
    ArrayBuilders$LongBuilder _longBuilder = null;
    ArrayBuilders$FloatBuilder _floatBuilder = null;
    ArrayBuilders$DoubleBuilder _doubleBuilder = null;

    public ArrayBuilders$BooleanBuilder getBooleanBuilder() {
        if (this._booleanBuilder == null) {
            this._booleanBuilder = new ArrayBuilders$BooleanBuilder();
        }

        return this._booleanBuilder;
    }

    public ArrayBuilders$ByteBuilder getByteBuilder() {
        if (this._byteBuilder == null) {
            this._byteBuilder = new ArrayBuilders$ByteBuilder();
        }

        return this._byteBuilder;
    }

    public ArrayBuilders$ShortBuilder getShortBuilder() {
        if (this._shortBuilder == null) {
            this._shortBuilder = new ArrayBuilders$ShortBuilder();
        }

        return this._shortBuilder;
    }

    public ArrayBuilders$IntBuilder getIntBuilder() {
        if (this._intBuilder == null) {
            this._intBuilder = new ArrayBuilders$IntBuilder();
        }

        return this._intBuilder;
    }

    public ArrayBuilders$LongBuilder getLongBuilder() {
        if (this._longBuilder == null) {
            this._longBuilder = new ArrayBuilders$LongBuilder();
        }

        return this._longBuilder;
    }

    public ArrayBuilders$FloatBuilder getFloatBuilder() {
        if (this._floatBuilder == null) {
            this._floatBuilder = new ArrayBuilders$FloatBuilder();
        }

        return this._floatBuilder;
    }

    public ArrayBuilders$DoubleBuilder getDoubleBuilder() {
        if (this._doubleBuilder == null) {
            this._doubleBuilder = new ArrayBuilders$DoubleBuilder();
        }

        return this._doubleBuilder;
    }

    public static HashSet arrayToSet(Object[] var0) {
        HashSet var1 = new HashSet();
        if (var0 != null) {
            for (Object var5 : var0) {
                var1.add(var5);
            }
        }

        return var1;
    }

    public static ArrayList arrayToList(Object[] var0) {
        ArrayList var1 = new ArrayList();
        if (var0 != null) {
            for (Object var5 : var0) {
                var1.add(var5);
            }
        }

        return var1;
    }

    public static HashSet setAndArray(Set var0, Object[] var1) {
        HashSet var2 = new HashSet();
        if (var0 != null) {
            var2.addAll(var0);
        }

        if (var1 != null) {
            for (Object var6 : var1) {
                var2.add(var6);
            }
        }

        return var2;
    }

    public static List addToList(List var0, Object var1) {
        if (var0 == null) {
            var0 = new ArrayList();
        }

        var0.add(var1);
        return var0;
    }

    public static Object[] insertInList(Object[] var0, Object var1) {
        int var2 = var0.length;
        Object[] var3 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var2 + 1);
        if (var2 > 0) {
            System.arraycopy(var0, 0, var3, 1, var2);
        }

        var3[0] = var1;
        return var3;
    }

    public static Object[] insertInListNoDup(Object[] var0, Object var1) {
        int var2 = var0.length;

        for (int var3 = 0; var3 < var2; var3++) {
            if (var0[var3] == var1) {
                if (var3 == 0) {
                    return var0;
                }

                Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var2);
                System.arraycopy(var0, 0, var4, 1, var3);
                var0[0] = var1;
                return var4;
            }
        }

        Object[] var5 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var2 + 1);
        if (var2 > 0) {
            System.arraycopy(var0, 0, var5, 1, var2);
        }

        var5[0] = var1;
        return var5;
    }

    public static Iterator arrayAsIterator(Object[] var0) {
        return new ArrayBuilders$ArrayIterator(var0);
    }

    public static Iterable arrayAsIterable(Object[] var0) {
        return new ArrayBuilders$ArrayIterator(var0);
    }
}

