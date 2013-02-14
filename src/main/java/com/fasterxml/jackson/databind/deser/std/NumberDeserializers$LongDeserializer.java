package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$LongDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Long> {
    public NumberDeserializers$LongDeserializer(Class<Long> var1, Long var2) {
        super(var1, var2);
    }

    public Long deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseLong(var1, var2);
    }
}

