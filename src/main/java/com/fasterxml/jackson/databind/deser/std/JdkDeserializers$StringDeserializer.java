package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.Base64Variants;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class JdkDeserializers$StringDeserializer extends StdScalarDeserializer<String> {
    public JdkDeserializers$StringDeserializer() {
        super(String.class);
    }

    public String deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_STRING) {
            return var1.getText();
        }

        if (var3 == JsonToken.VALUE_EMBEDDED_OBJECT) {
            Object var4 = var1.getEmbeddedObject();
            if (var4 == null) {
                return null;
            } else {
                return var4 instanceof byte[] ? Base64Variants.getDefaultVariant().encode((byte[])var4, false) : var4.toString();
            }
        } else if (var3.isScalarValue()) {
            return var1.getText();
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    public String deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return this.deserialize(var1, var2);
    }
}

