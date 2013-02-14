package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$DoubleDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Double> {
    public NumberDeserializers$DoubleDeserializer(Class<Double> var1, Double var2) {
        super(var1, var2);
    }

    public Double deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseDouble(var1, var2);
    }

    public Double deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return this._parseDouble(var1, var2);
    }
}

