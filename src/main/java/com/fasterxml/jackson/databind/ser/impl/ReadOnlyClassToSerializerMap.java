package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.ser.SerializerCache$TypeKey;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ReadOnlyClassToSerializerMap {
    protected final JsonSerializerMap _map;
    protected final SerializerCache$TypeKey _cacheKey = new SerializerCache$TypeKey(this.getClass(), false);

    private ReadOnlyClassToSerializerMap(JsonSerializerMap var1) {
        this._map = var1;
    }

    public ReadOnlyClassToSerializerMap instance() {
        return new ReadOnlyClassToSerializerMap(this._map);
    }

    public static ReadOnlyClassToSerializerMap from(HashMap<SerializerCache$TypeKey, JsonSerializer<Object>> var0) {
        return new ReadOnlyClassToSerializerMap(new JsonSerializerMap(var0));
    }

    public JsonSerializer<Object> typedValueSerializer(JavaType var1) {
        this._cacheKey.resetTyped(var1);
        return this._map.find(this._cacheKey);
    }

    public JsonSerializer<Object> typedValueSerializer(Class<?> var1) {
        this._cacheKey.resetTyped(var1);
        return this._map.find(this._cacheKey);
    }

    public JsonSerializer<Object> untypedValueSerializer(Class<?> var1) {
        this._cacheKey.resetUntyped(var1);
        return this._map.find(this._cacheKey);
    }

    public JsonSerializer<Object> untypedValueSerializer(JavaType var1) {
        this._cacheKey.resetUntyped(var1);
        return this._map.find(this._cacheKey);
    }
}

