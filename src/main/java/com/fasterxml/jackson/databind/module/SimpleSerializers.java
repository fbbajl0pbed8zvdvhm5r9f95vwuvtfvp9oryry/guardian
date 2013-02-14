package com.fasterxml.jackson.databind.module;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.Serializers$Base;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.type.ClassKey;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapLikeType;
import com.fasterxml.jackson.databind.type.MapType;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleSerializers extends Serializers$Base {
    protected HashMap<ClassKey, JsonSerializer<?>> _classMappings = null;
    protected HashMap<ClassKey, JsonSerializer<?>> _interfaceMappings = null;

    public void addSerializer(JsonSerializer<?> var1) {
        Class var2 = var1.handledType();
        if (var2 != null && var2 != Object.class) {
            this._addSerializer(var2, var1);
        } else {
            throw new IllegalArgumentException(
                "JsonSerializer of type "
                    + var1.getClass().getName()
                    + " does not define valid handledType() -- must either register with method that takes type argument "
                    + " or make serializer extend 'com.fasterxml.jackson.databind.ser.std.StdSerializer'"
            );
        }
    }

    public <T> void addSerializer(Class<? extends T> var1, JsonSerializer<T> var2) {
        this._addSerializer(var1, var2);
    }

    private void _addSerializer(Class<?> var1, JsonSerializer<?> var2) {
        ClassKey var3 = new ClassKey(var1);
        if (var1.isInterface()) {
            if (this._interfaceMappings == null) {
                this._interfaceMappings = new HashMap<>();
            }

            this._interfaceMappings.put(var3, var2);
        } else {
            if (this._classMappings == null) {
                this._classMappings = new HashMap<>();
            }

            this._classMappings.put(var3, var2);
        }
    }

    @Override
    public JsonSerializer<?> findSerializer(SerializationConfig var1, JavaType var2, BeanDescription var3) {
        Class var4 = var2.getRawClass();
        ClassKey var5 = new ClassKey(var4);
        JsonSerializer var6 = null;
        if (var4.isInterface()) {
            if (this._interfaceMappings != null) {
                var6 = this._interfaceMappings.get(var5);
                if (var6 != null) {
                    return var6;
                }
            }
        } else if (this._classMappings != null) {
            var6 = this._classMappings.get(var5);
            if (var6 != null) {
                return var6;
            }

            for (Class var7 = var4; var7 != null; var7 = var7.getSuperclass()) {
                var5.reset(var7);
                var6 = this._classMappings.get(var5);
                if (var6 != null) {
                    return var6;
                }
            }
        }

        if (this._interfaceMappings != null) {
            var6 = this._findInterfaceMapping(var4, var5);
            if (var6 != null) {
                return var6;
            }

            if (!var4.isInterface()) {
                while ((var4 = var4.getSuperclass()) != null) {
                    var6 = this._findInterfaceMapping(var4, var5);
                    if (var6 != null) {
                        return var6;
                    }
                }
            }
        }

        return null;
    }

    @Override
    public JsonSerializer<?> findArraySerializer(
        SerializationConfig var1, ArrayType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return this.findSerializer(var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> findCollectionSerializer(
        SerializationConfig var1, CollectionType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return this.findSerializer(var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> findCollectionLikeSerializer(
        SerializationConfig var1, CollectionLikeType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return this.findSerializer(var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> findMapSerializer(
        SerializationConfig var1, MapType var2, BeanDescription var3, JsonSerializer<Object> var4, TypeSerializer var5, JsonSerializer<Object> var6
    ) {
        return this.findSerializer(var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> findMapLikeSerializer(
        SerializationConfig var1, MapLikeType var2, BeanDescription var3, JsonSerializer<Object> var4, TypeSerializer var5, JsonSerializer<Object> var6
    ) {
        return this.findSerializer(var1, var2, var3);
    }

    protected JsonSerializer<?> _findInterfaceMapping(Class<?> var1, ClassKey var2) {
        for (Class var6 : var1.getInterfaces()) {
            var2.reset(var6);
            JsonSerializer var7 = this._interfaceMappings.get(var2);
            if (var7 != null) {
                return var7;
            }

            var7 = this._findInterfaceMapping(var6, var2);
            if (var7 != null) {
                return var7;
            }
        }

        return null;
    }
}

