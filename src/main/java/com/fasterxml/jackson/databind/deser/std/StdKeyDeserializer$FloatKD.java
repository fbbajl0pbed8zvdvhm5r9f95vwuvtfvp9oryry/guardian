package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$FloatKD extends StdKeyDeserializer {
    StdKeyDeserializer$FloatKD() {
        super(Float.class);
    }

    public Float _parse(String var1, DeserializationContext var2) {
        return (float)this._parseDouble(var1);
    }
}

