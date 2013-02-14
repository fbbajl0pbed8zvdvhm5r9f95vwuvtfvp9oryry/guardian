package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeySerializers$CalendarKeySerializer extends StdSerializer<Calendar> {
    protected static final JsonSerializer<?> instance = new StdKeySerializers$CalendarKeySerializer();

    public StdKeySerializers$CalendarKeySerializer() {
        super(Calendar.class);
    }

    public void serialize(Calendar var1, JsonGenerator var2, SerializerProvider var3) {
        var3.defaultSerializeDateKey(var1.getTimeInMillis(), var2);
    }
}

