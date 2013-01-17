package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.util.Calendar;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$CalendarKD extends StdKeyDeserializer {
    protected StdKeyDeserializer$CalendarKD() {
        super(Calendar.class);
    }

    @Override
    public Object _parse(String var1, DeserializationContext var2) {
        Date var3 = var2.parseDate(var1);
        return var3 == null ? null : var2.constructCalendar(var3);
    }
}

