package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$CharKD extends StdKeyDeserializer {
    StdKeyDeserializer$CharKD() {
        super(Character.class);
    }

    public Character _parse(String var1, DeserializationContext var2) {
        if (var1.length() == 1) {
            return var1.charAt(0);
        } else {
            throw var2.weirdKeyException(this._keyClass, var1, "can only convert 1-character Strings");
        }
    }
}

