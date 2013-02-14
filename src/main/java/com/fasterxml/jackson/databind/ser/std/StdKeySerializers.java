package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import java.util.Calendar;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeySerializers {
    protected static final JsonSerializer<Object> DEFAULT_KEY_SERIALIZER = new StdKeySerializer();
    protected static final JsonSerializer<Object> DEFAULT_STRING_SERIALIZER = new StdKeySerializers$StringKeySerializer();

    private StdKeySerializers() {
    }

    public static JsonSerializer<Object> getStdKeySerializer(JavaType var0) {
        if (var0 == null) {
            return DEFAULT_KEY_SERIALIZER;
        } else {
            Class var1 = var0.getRawClass();
            if (var1 == String.class) {
                return DEFAULT_STRING_SERIALIZER;
            } else if (var1 == Object.class) {
                return DEFAULT_KEY_SERIALIZER;
            } else if (Date.class.isAssignableFrom(var1)) {
                return (JsonSerializer<Object>)StdKeySerializers$DateKeySerializer.instance;
            } else {
                return (JsonSerializer<Object>)(Calendar.class.isAssignableFrom(var1)
                    ? StdKeySerializers$CalendarKeySerializer.instance
                    : DEFAULT_KEY_SERIALIZER);
            }
        }
    }
}

