package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberDeserializers$CharacterDeserializer extends NumberDeserializers$PrimitiveOrWrapperDeserializer<Character> {
    public NumberDeserializers$CharacterDeserializer(Class<Character> var1, Character var2) {
        super(var1, var2);
    }

    public Character deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.VALUE_NUMBER_INT) {
            int var4 = var1.getIntValue();
            if (var4 >= 0 && var4 <= 65535) {
                return (char)var4;
            }
        } else if (var3 == JsonToken.VALUE_STRING) {
            String var5 = var1.getText();
            if (var5.length() == 1) {
                return var5.charAt(0);
            }

            if (var5.length() == 0) {
                return this.getEmptyValue();
            }
        }

        throw var2.mappingException(this._valueClass, var3);
    }
}

