package com.fasterxml.jackson.databind.util;

import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.AnnotationIntrospector;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class EnumValues {
    private final EnumMap<?, SerializedString> _values;

    private EnumValues(Map<Enum<?>, SerializedString> var1) {
        this._values = new EnumMap<>(var1);
    }

    public static EnumValues construct(Class<Enum<?>> var0, AnnotationIntrospector var1) {
        return constructFromName(var0, var1);
    }

    public static EnumValues constructFromName(Class<Enum<?>> var0, AnnotationIntrospector var1) {
        Class var2 = ClassUtil.findEnumType(var0);
        Enum[] var3 = (Enum[])var2.getEnumConstants();
        if (var3 == null) {
            throw new IllegalArgumentException("Can not determine enum constants for Class " + var0.getName());
        }

        HashMap var4 = new HashMap();

        for (Enum var8 : var3) {
            String var9 = var1.findEnumValue(var8);
            var4.put(var8, new SerializedString(var9));
        }

        return new EnumValues(var4);
    }

    public static EnumValues constructFromToString(Class<Enum<?>> var0, AnnotationIntrospector var1) {
        Class var2 = ClassUtil.findEnumType(var0);
        Enum[] var3 = (Enum[])var2.getEnumConstants();
        if (var3 == null) {
            throw new IllegalArgumentException("Can not determine enum constants for Class " + var0.getName());
        }

        HashMap var4 = new HashMap();

        for (Enum var8 : var3) {
            var4.put(var8, new SerializedString(var8.toString()));
        }

        return new EnumValues(var4);
    }

    public SerializedString serializedValueFor(Enum<?> var1) {
        return this._values.get(var1);
    }

    public Collection<SerializedString> values() {
        return this._values.values();
    }
}

