package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.io.IOException;
import java.util.Locale;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$LocaleKD extends StdKeyDeserializer {
    protected JdkDeserializers$LocaleDeserializer _localeDeserializer = new JdkDeserializers$LocaleDeserializer();

    StdKeyDeserializer$LocaleKD() {
        super(Locale.class);
    }

    protected Locale _parse(String var1, DeserializationContext var2) {
        try {
            return this._localeDeserializer._deserialize(var1, var2);
        } catch (IOException var4) {
            throw var2.weirdKeyException(this._keyClass, var1, "unable to parse key as locale");
        }
    }
}

