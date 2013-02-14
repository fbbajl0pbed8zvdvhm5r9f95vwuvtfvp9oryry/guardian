package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class JdkDeserializers$LocaleDeserializer extends FromStringDeserializer<Locale> {
    public JdkDeserializers$LocaleDeserializer() {
        super(Locale.class);
    }

    protected Locale _deserialize(String var1, DeserializationContext var2) {
        int var3 = var1.indexOf(95);
        if (var3 < 0) {
            return new Locale(var1);
        }

        String var4 = var1.substring(0, var3);
        var1 = var1.substring(var3 + 1);
        var3 = var1.indexOf(95);
        if (var3 < 0) {
            return new Locale(var4, var1);
        }

        String var5 = var1.substring(0, var3);
        return new Locale(var4, var5, var1.substring(var3 + 1));
    }
}

