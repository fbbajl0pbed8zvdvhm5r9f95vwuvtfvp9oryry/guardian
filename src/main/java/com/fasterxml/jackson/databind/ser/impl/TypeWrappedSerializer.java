package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TypeWrappedSerializer extends JsonSerializer<Object> {
    protected final TypeSerializer _typeSerializer;
    protected final JsonSerializer<Object> _serializer;

    public TypeWrappedSerializer(TypeSerializer var1, JsonSerializer<?> var2) {
        this._typeSerializer = var1;
        this._serializer = var2;
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        this._serializer.serializeWithType(var1, var2, var3, this._typeSerializer);
    }

    @Override
    public void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        this._serializer.serializeWithType(var1, var2, var3, var4);
    }

    @Override
    public Class<Object> handledType() {
        return Object.class;
    }
}

