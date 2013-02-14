package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$ByteDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Byte> {
    public NumberDeserializers$ByteDeserializer(Class<Byte> var1, Byte var2) {
        super(var1, var2);
    }

    public Byte deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseByte(var1, var2);
    }
}

