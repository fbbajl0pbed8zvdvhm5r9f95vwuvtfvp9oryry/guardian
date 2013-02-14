package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeySerializers$DateKeySerializer extends StdSerializer<Date> {
    protected static final JsonSerializer<?> instance = new StdKeySerializers$DateKeySerializer();

    public StdKeySerializers$DateKeySerializer() {
        super(Date.class);
    }

    public void serialize(Date var1, JsonGenerator var2, SerializerProvider var3) {
        var3.defaultSerializeDateKey(var1, var2);
    }
}

