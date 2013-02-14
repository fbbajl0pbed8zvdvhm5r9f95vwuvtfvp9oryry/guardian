package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class PrimitiveArrayDeserializers$CharDeser extends PrimitiveArrayDeserializers$Base<char[]> {
    public PrimitiveArrayDeserializers$CharDeser() {
        super(char[].class);
    }

    public char[] deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING) {
            char[] var10 = var1.getTextCharacters();
            int var11 = var1.getTextOffset();
            int var6 = var1.getTextLength();
            char[] var7 = new char[var6];
            System.arraycopy(var10, var11, var7, 0, var6);
            return var7;
        }

        if (var1.isExpectedStartArrayToken()) {
            StringBuilder var9 = new StringBuilder(64);

            while ((var3 = var1.nextToken()) != JsonToken.END_ARRAY) {
                if (var3 != JsonToken.VALUE_STRING) {
                    throw var2.mappingException(char.class);
                }

                String var5 = var1.getText();
                if (var5.length() != 1) {
                    throw JsonMappingException.from(var1, "Can not convert a JSON String of length " + var5.length() + " into a char element of char array");
                }

                var9.append(var5.charAt(0));
            }

            return var9.toString().toCharArray();
        } else {
            if (var3 == JsonToken.VALUE_EMBEDDED_OBJECT) {
                Object var4 = var1.getEmbeddedObject();
                if (var4 == null) {
                    return null;
                }

                if (var4 instanceof char[]) {
                    return (char[])var4;
                }

                if (var4 instanceof String) {
                    return ((String)var4).toCharArray();
                }

                if (var4 instanceof byte[]) {
                    return Base64Variants.getDefaultVariant().encode((byte[])var4, false).toCharArray();
                }
            }

            throw var2.mappingException(this._valueClass);
        }
    }
}

