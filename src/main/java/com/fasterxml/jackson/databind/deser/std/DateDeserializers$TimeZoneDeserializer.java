package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import java.util.TimeZone;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DateDeserializers$TimeZoneDeserializer extends FromStringDeserializer<TimeZone> {
    public DateDeserializers$TimeZoneDeserializer() {
        super(TimeZone.class);
    }

    protected TimeZone _deserialize(String var1, DeserializationContext var2) {
        return TimeZone.getTimeZone(var1);
    }
}

