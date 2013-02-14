package com.fasterxml.jackson.databind.module;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.KeyDeserializer;
import com.fasterxml.jackson.databind.deser.Deserializers;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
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
public class SimpleDeserializers implements Deserializers {
    protected HashMap<ClassKey, JsonDeserializer<?>> _classMappings = null;

    public <T> void addDeserializer(Class<T> var1, JsonDeserializer<? extends T> var2) {
        ClassKey var3 = new ClassKey(var1);
        if (this._classMappings == null) {
            this._classMappings = new HashMap<>();
        }

        this._classMappings.put(var3, var2);
    }

    @Override
    public JsonDeserializer<?> findArrayDeserializer(
        ArrayType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findBeanDeserializer(JavaType var1, DeserializationConfig var2, BeanDescription var3) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findCollectionDeserializer(
        CollectionType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findCollectionLikeDeserializer(
        CollectionLikeType var1, DeserializationConfig var2, BeanDescription var3, TypeDeserializer var4, JsonDeserializer<?> var5
    ) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findEnumDeserializer(Class<?> var1, DeserializationConfig var2, BeanDescription var3) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1));
    }

    @Override
    public JsonDeserializer<?> findMapDeserializer(
        MapType var1, DeserializationConfig var2, BeanDescription var3, KeyDeserializer var4, TypeDeserializer var5, JsonDeserializer<?> var6
    ) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findMapLikeDeserializer(
        MapLikeType var1, DeserializationConfig var2, BeanDescription var3, KeyDeserializer var4, TypeDeserializer var5, JsonDeserializer<?> var6
    ) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1.getRawClass()));
    }

    @Override
    public JsonDeserializer<?> findTreeNodeDeserializer(Class<? extends JsonNode> var1, DeserializationConfig var2, BeanDescription var3) {
        return this._classMappings == null ? null : this._classMappings.get(new ClassKey(var1));
    }
}

