package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class DateDeserializers$CalendarDeserializer extends DateDeserializers$DateBasedDeserializer<Calendar> {
    protected final Class<? extends Calendar> _calendarClass;

    public DateDeserializers$CalendarDeserializer() {
        super(Calendar.class);
        this._calendarClass = null;
    }

    public DateDeserializers$CalendarDeserializer(Class<? extends Calendar> var1) {
        super(var1);
        this._calendarClass = var1;
    }

    public DateDeserializers$CalendarDeserializer(DateDeserializers$CalendarDeserializer var1, DateFormat var2, String var3) {
        super(var1, var2, var3);
        this._calendarClass = var1._calendarClass;
    }

    protected DateDeserializers$CalendarDeserializer withDateFormat(DateFormat var1, String var2) {
        return new DateDeserializers$CalendarDeserializer(this, var1, var2);
    }

    public Calendar deserialize(JsonParser var1, DeserializationContext var2) {
        Date var3 = this._parseDate(var1, var2);
        if (var3 == null) {
            return null;
        }

        if (this._calendarClass == null) {
            return var2.constructCalendar(var3);
        }

        try {
            Calendar var4 = this._calendarClass.newInstance();
            var4.setTimeInMillis(var3.getTime());
            return var4;
        } catch (Exception var5) {
            throw var2.instantiationException(this._calendarClass, var5);
        }
    }
}

