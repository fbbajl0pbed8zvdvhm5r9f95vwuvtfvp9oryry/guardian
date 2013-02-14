package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.util.Currency;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$CurrencyDeserializer extends FromStringDeserializer<Currency> {
    public JdkDeserializers$CurrencyDeserializer() {
        super(Currency.class);
    }

    protected Currency _deserialize(String var1, DeserializationContext var2) {
        return Currency.getInstance(var1);
    }
}

