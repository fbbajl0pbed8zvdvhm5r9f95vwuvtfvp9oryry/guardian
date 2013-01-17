package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.ArrayBuilders$DoubleBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class PrimitiveArrayDeserializers$DoubleDeser extends PrimitiveArrayDeserializers$Base {
    public PrimitiveArrayDeserializers$DoubleDeser() {
        super(double[].class);
    }

    public double[] deserialize(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2);
        }

        ArrayBuilders$DoubleBuilder var3 = var2.getArrayBuilders().getDoubleBuilder();
        double[] var4 = (double[])var3.resetAndStart();
        int var5 = 0;

        while (var1.nextToken() != JsonToken.END_ARRAY) {
            double var6 = this._parseDoublePrimitive(var1, var2);
            if (var5 >= var4.length) {
                var4 = (double[])var3.appendCompletedChunk(var4, var5);
                var5 = 0;
            }

            var4[var5++] = var6;
        }

        return (double[])var3.completeAndClearBuffer(var4, var5);
    }

    private final double[] handleNonArray(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.VALUE_STRING
            && var2.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
            && var1.getText().length() == 0) {
            return null;
        } else if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            throw var2.mappingException(this._valueClass);
        } else {
            return new double[]{this._parseDoublePrimitive(var1, var2)};
        }
    }
}

