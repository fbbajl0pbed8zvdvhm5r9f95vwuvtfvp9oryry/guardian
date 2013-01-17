package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$ByteKD extends StdKeyDeserializer {
    StdKeyDeserializer$ByteKD() {
        super(Byte.class);
    }

    public Byte _parse(String var1, DeserializationContext var2) {
        int var3 = this._parseInt(var1);
        if (var3 >= -128 && var3 <= 255) {
            return (byte)var3;
        } else {
            throw var2.weirdKeyException(this._keyClass, var1, "overflow, value can not be represented as 8-bit value");
        }
    }
}

