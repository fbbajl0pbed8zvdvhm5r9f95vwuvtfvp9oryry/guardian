package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.math.BigDecimal;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$NumberDeserializer extends StdScalarDeserializer<Number> {
    public NumberDeserializers$NumberDeserializer() {
        super(Number.class);
    }

    public Number deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            return var2.isEnabled(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS) ? var1.getBigIntegerValue() : var1.getNumberValue();
        }

        if (var3 == JsonToken.VALUE_NUMBER_FLOAT) {
            return var2.isEnabled(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS) ? var1.getDecimalValue() : var1.getDoubleValue();
        }

        if (var3 == JsonToken.VALUE_STRING) {
            String var4 = var1.getText().trim();

            try {
                if (var4.indexOf(46) >= 0) {
                    return var2.isEnabled(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS) ? new BigDecimal(var4) : new Double(var4);
                }

                if (var2.isEnabled(DeserializationFeature.USE_BIG_INTEGER_FOR_INTS)) {
                    return new BigInteger(var4);
                }

                long var5 = Long.parseLong(var4);
                return var5 <= 2147483647L && var5 >= -2147483648L ? (int)var5 : var5;
            } catch (IllegalArgumentException var7) {
                throw var2.weirdStringException(this._valueClass, "not a valid number");
            }
        } else {
            throw var2.mappingException(this._valueClass, var3);
        }
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        switch (var1.getCurrentToken()) {
            case VALUE_NUMBER_INT:
            case VALUE_NUMBER_FLOAT:
            case VALUE_STRING:
                return this.deserialize(var1, var2);
            default:
                return var3.deserializeTypedFromScalar(var1, var2);
        }
    }
}

