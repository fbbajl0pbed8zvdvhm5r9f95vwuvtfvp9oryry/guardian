package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class TypeWrappedDeserializer extends JsonDeserializer<Object> {
    final TypeDeserializer _typeDeserializer;
    final JsonDeserializer<Object> _deserializer;

    public TypeWrappedDeserializer(TypeDeserializer var1, JsonDeserializer<Object> var2) {
        this._typeDeserializer = var1;
        this._deserializer = var2;
    }

    @Override
    public Object deserialize(JsonParser var1, DeserializationContext var2) {
        return this._deserializer.deserializeWithType(var1, var2, this._typeDeserializer);
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        throw new IllegalStateException("Type-wrapped deserializer's deserializeWithType should never get called");
    }
}

