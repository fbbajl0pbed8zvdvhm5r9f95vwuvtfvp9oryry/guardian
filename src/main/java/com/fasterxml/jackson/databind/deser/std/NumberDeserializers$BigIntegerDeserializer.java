package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.math.BigInteger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class NumberDeserializers$BigIntegerDeserializer extends StdScalarDeserializer<BigInteger> {
    public NumberDeserializers$BigIntegerDeserializer() {
        super(BigInteger.class);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    public BigInteger deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            switch (var1.getNumberType()) {
                case INT:
                case LONG:
                    return BigInteger.valueOf(var1.getLongValue());
            }
        } else {
            if (var3 == JsonToken.VALUE_NUMBER_FLOAT) {
                return var1.getDecimalValue().toBigInteger();
            }

            if (var3 != JsonToken.VALUE_STRING) {
                throw var2.mappingException(this._valueClass, var3);
            }
        }

        String var4 = var1.getText().trim();
        if (var4.length() == 0) {
            return null;
        }

        try {
            return new BigInteger(var4);
        } catch (IllegalArgumentException var6) {
            throw var2.weirdStringException(this._valueClass, "not a valid representation");
        }
    }
}

