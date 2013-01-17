package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.util.ArrayBuilders$ByteBuilder;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class PrimitiveArrayDeserializers$ByteDeser extends PrimitiveArrayDeserializers$Base {
    public PrimitiveArrayDeserializers$ByteDeser() {
        super(byte[].class);
    }

    public byte[] deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING) {
            return var1.getBinaryValue(var2.getBase64Variant());
        }

        if (var3 == JsonToken.VALUE_EMBEDDED_OBJECT) {
            Object var4 = var1.getEmbeddedObject();
            if (var4 == null) {
                return null;
            }

            if (var4 instanceof byte[]) {
                return (byte[])var4;
            }
        }

        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2);
        }

        ArrayBuilders$ByteBuilder var9 = var2.getArrayBuilders().getByteBuilder();
        byte[] var5 = (byte[])var9.resetAndStart();
        int var6 = 0;

        while ((var3 = var1.nextToken()) != JsonToken.END_ARRAY) {
            byte var7;
            if (var3 != JsonToken.VALUE_NUMBER_INT && var3 != JsonToken.VALUE_NUMBER_FLOAT) {
                if (var3 != JsonToken.VALUE_NULL) {
                    throw var2.mappingException(this._valueClass.getComponentType());
                }

                var7 = 0;
            } else {
                var7 = var1.getByteValue();
            }

            if (var6 >= var5.length) {
                var5 = (byte[])var9.appendCompletedChunk(var5, var6);
                var6 = 0;
            }

            var5[var6++] = var7;
        }

        return (byte[])var9.completeAndClearBuffer(var5, var6);
    }

    private final byte[] handleNonArray(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.VALUE_STRING
            && var2.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)
            && var1.getText().length() == 0) {
            return null;
        }

        if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            throw var2.mappingException(this._valueClass);
        }

        JsonToken var4 = var1.getCurrentToken();
        byte var3;
        if (var4 != JsonToken.VALUE_NUMBER_INT && var4 != JsonToken.VALUE_NUMBER_FLOAT) {
            if (var4 != JsonToken.VALUE_NULL) {
                throw var2.mappingException(this._valueClass.getComponentType());
            }

            var3 = 0;
        } else {
            var3 = var1.getByteValue();
        }

        return new byte[]{var3};
    }
}

