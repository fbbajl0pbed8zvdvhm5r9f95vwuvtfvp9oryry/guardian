package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.ObjectBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class PrimitiveArrayDeserializers$StringDeser extends PrimitiveArrayDeserializers$Base<String[]> {
    public PrimitiveArrayDeserializers$StringDeser() {
        super(String[].class);
    }

    public String[] deserialize(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2);
        }

        ObjectBuffer var3 = var2.leaseObjectBuffer();
        Object[] var4 = var3.resetAndStart();
        int var5 = 0;

        JsonToken var6;
        while ((var6 = var1.nextToken()) != JsonToken.END_ARRAY) {
            String var7 = var6 == JsonToken.VALUE_NULL ? null : var1.getText();
            if (var5 >= var4.length) {
                var4 = var3.appendCompletedChunk(var4);
                var5 = 0;
            }

            var4[var5++] = var7;
        }

        String[] var8 = var3.completeAndClearBuffer(var4, var5, String.class);
        var2.returnObjectBuffer(var3);
        return var8;
    }

    private final String[] handleNonArray(JsonParser var1, DeserializationContext var2) {
        if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            if (var1.getCurrentToken() == JsonToken.VALUE_STRING && var2.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)) {
                String var3 = var1.getText();
                if (var3.length() == 0) {
                    return null;
                }
            }

            throw var2.mappingException(this._valueClass);
        } else {
            return new String[]{var1.getCurrentToken() == JsonToken.VALUE_NULL ? null : var1.getText()};
        }
    }
}

