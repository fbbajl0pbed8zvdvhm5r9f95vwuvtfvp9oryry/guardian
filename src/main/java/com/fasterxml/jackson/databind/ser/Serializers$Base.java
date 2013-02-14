package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationConfig;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.type.CollectionLikeType;
import com.fasterxml.jackson.databind.type.CollectionType;
import com.fasterxml.jackson.databind.type.MapLikeType;
import com.fasterxml.jackson.databind.type.MapType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class Serializers$Base implements Serializers {
    @Override
    public JsonSerializer<?> findSerializer(SerializationConfig var1, JavaType var2, BeanDescription var3) {
        return null;
    }

    @Override
    public JsonSerializer<?> findArraySerializer(
        SerializationConfig var1, ArrayType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return null;
    }

    @Override
    public JsonSerializer<?> findCollectionSerializer(
        SerializationConfig var1, CollectionType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return null;
    }

    @Override
    public JsonSerializer<?> findCollectionLikeSerializer(
        SerializationConfig var1, CollectionLikeType var2, BeanDescription var3, TypeSerializer var4, JsonSerializer<Object> var5
    ) {
        return null;
    }

    @Override
    public JsonSerializer<?> findMapSerializer(
        SerializationConfig var1, MapType var2, BeanDescription var3, JsonSerializer<Object> var4, TypeSerializer var5, JsonSerializer<Object> var6
    ) {
        return null;
    }

    @Override
    public JsonSerializer<?> findMapLikeSerializer(
        SerializationConfig var1, MapLikeType var2, BeanDescription var3, JsonSerializer<Object> var4, TypeSerializer var5, JsonSerializer<Object> var6
    ) {
        return null;
    }
}

