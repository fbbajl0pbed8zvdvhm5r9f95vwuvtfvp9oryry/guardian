package com.fasterxml.jackson.databind.deser.std;

import java.util.GregorianCalendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DateDeserializers {
    public static StdDeserializer<?>[] all() {
        return new StdDeserializer[]{
            new DateDeserializers$CalendarDeserializer(),
            new DateDeserializers$DateDeserializer(),
            new DateDeserializers$CalendarDeserializer(GregorianCalendar.class),
            new DateDeserializers$SqlDateDeserializer(),
            new DateDeserializers$TimestampDeserializer(),
            new DateDeserializers$TimeZoneDeserializer()
        };
    }
}

