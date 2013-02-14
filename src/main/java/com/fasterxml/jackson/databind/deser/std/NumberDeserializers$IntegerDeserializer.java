package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$IntegerDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Integer> {
    public NumberDeserializers$IntegerDeserializer(Class<Integer> var1, Integer var2) {
        super(var1, var2);
    }

    public Integer deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseInteger(var1, var2);
    }

    public Integer deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return this._parseInteger(var1, var2);
    }
}

