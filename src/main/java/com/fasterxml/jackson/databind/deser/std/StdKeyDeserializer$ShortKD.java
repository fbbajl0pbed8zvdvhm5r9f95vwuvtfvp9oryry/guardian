package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$ShortKD extends StdKeyDeserializer {
    StdKeyDeserializer$ShortKD() {
        super(Integer.class);
    }

    public Short _parse(String var1, DeserializationContext var2) {
        int var3 = this._parseInt(var1);
        if (var3 >= -32768 && var3 <= 32767) {
            return (short)var3;
        } else {
            throw var2.weirdKeyException(this._keyClass, var1, "overflow, value can not be represented as 16-bit value");
        }
    }
}

