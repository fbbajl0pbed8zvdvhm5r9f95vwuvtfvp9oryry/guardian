package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertySerializerMap$Double extends PropertySerializerMap {
    private final Class<?> _type1;
    private final Class<?> _type2;
    private final JsonSerializer<Object> _serializer1;
    private final JsonSerializer<Object> _serializer2;

    public PropertySerializerMap$Double(Class<?> var1, JsonSerializer<Object> var2, Class<?> var3, JsonSerializer<Object> var4) {
        this._type1 = var1;
        this._serializer1 = var2;
        this._type2 = var3;
        this._serializer2 = var4;
    }

    @Override
    public JsonSerializer<Object> serializerFor(Class<?> var1) {
        if (var1 == this._type1) {
            return this._serializer1;
        } else {
            return var1 == this._type2 ? this._serializer2 : null;
        }
    }

    @Override
    public PropertySerializerMap newWith(Class<?> var1, JsonSerializer<Object> var2) {
        PropertySerializerMap$TypeAndSerializer[] var3 = new PropertySerializerMap$TypeAndSerializer[]{
            new PropertySerializerMap$TypeAndSerializer(this._type1, this._serializer1),
            new PropertySerializerMap$TypeAndSerializer(this._type2, this._serializer2)
        };
        return new PropertySerializerMap$Multi(var3);
    }
}

