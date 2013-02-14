package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.math.BigDecimal;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class NumberDeserializers$BigDecimalDeserializer extends StdScalarDeserializer<BigDecimal> {
    public NumberDeserializers$BigDecimalDeserializer() {
        super(BigDecimal.class);
    }

    public BigDecimal deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT || var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var1.getDecimalValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();
            if (var4.length() == 0) {
                return null;
            }

            try {
                return new BigDecimal(var4);
            } catch (IllegalArgumentException var6) {
                throw var2.weirdStringException(this._valueClass, "not a valid representation");
            }
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }
}

