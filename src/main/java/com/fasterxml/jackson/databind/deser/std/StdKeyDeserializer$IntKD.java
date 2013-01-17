package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$IntKD extends StdKeyDeserializer {
    StdKeyDeserializer$IntKD() {
        super(Integer.class);
    }

    public Integer _parse(String var1, DeserializationContext var2) {
        return this._parseInt(var1);
    }
}

