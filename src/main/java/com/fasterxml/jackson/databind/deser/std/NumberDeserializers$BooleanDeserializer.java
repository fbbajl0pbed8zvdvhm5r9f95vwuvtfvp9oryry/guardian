package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$BooleanDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Boolean> {
    public NumberDeserializers$BooleanDeserializer(Class<Boolean> var1, Boolean var2) {
        super(var1, var2);
    }

    public Boolean deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseBoolean(var1, var2);
    }

    public Boolean deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return this._parseBoolean(var1, var2);
    }
}

