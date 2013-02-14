package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$FloatDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Float> {
    public NumberDeserializers$FloatDeserializer(Class<Float> var1, Float var2) {
        super(var1, var2);
    }

    public Float deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseFloat(var1, var2);
    }
}

