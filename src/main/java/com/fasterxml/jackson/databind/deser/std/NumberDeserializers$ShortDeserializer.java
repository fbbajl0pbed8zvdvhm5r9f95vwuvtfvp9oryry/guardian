package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$ShortDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Short> {
    public NumberDeserializers$ShortDeserializer(Class<Short> var1, Short var2) {
        super(var1, var2);
    }

    public Short deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseShort(var1, var2);
    }
}

