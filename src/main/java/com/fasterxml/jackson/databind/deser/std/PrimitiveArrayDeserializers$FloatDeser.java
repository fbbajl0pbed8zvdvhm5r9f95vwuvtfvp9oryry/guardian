package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.ArrayBuilders$FloatBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class PrimitiveArrayDeserializers$FloatDeser extends PrimitiveArrayDeserializers$Base {
    public PrimitiveArrayDeserializers$FloatDeser() {
        super(float[].class);
    }

    public float[] deserialize(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2);
        }

        ArrayBuilders$FloatBuilder var3 = var2.getArrayBuilders().getFloatBuilder();
        float[] var4 = (float[])var3.resetAndStart();
        int var5 = 0;

        while (var1.nextToken() != JsonToken.END_ARRAY) {
            float var6 = this._parseFloatPrimitive(var1, var2);
            if (var5 >= var4.length) {
                var4 = (float[])var3.appendCompletedChunk(var4, var5);
                var5 = 0;
            }

            var4[var5++] = var6;
        }

        return (float[])var3.completeAndClearBuffer(var4, var5);
    }

    private final float[] handleNonArray(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.VALUE_STRING
            && var2.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
            && var1.getText().length() == 0) {
            return null;
        } else if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            throw var2.mappingException(this._valueClass);
        } else {
            return new float[]{this._parseFloatPrimitive(var1, var2)};
        }
    }
}

