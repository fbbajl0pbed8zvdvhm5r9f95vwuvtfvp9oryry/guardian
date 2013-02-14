package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertySerializerMap$Single extends PropertySerializerMap {
    private final Class<?> _type;
    private final JsonSerializer<Object> _serializer;

    public PropertySerializerMap$Single(Class<?> var1, JsonSerializer<Object> var2) {
        this._type = var1;
        this._serializer = var2;
    }

    @Override
    public JsonSerializer<Object> serializerFor(Class<?> var1) {
        return var1 == this._type ? this._serializer : null;
    }

    @Override
    public PropertySerializerMap newWith(Class<?> var1, JsonSerializer<Object> var2) {
        return new PropertySerializerMap$Double(this._type, this._serializer, var1, var2);
    }
}

