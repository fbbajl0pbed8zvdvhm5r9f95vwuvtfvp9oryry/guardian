package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeySerializers$StringKeySerializer extends StdSerializer<String> {
    public StdKeySerializers$StringKeySerializer() {
        super(String.class);
    }

    public void serialize(String var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeFieldName(var1);
    }
}

