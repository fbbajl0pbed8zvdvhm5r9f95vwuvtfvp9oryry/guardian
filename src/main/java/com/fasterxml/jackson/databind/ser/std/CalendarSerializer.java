package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.text.DateFormat;
import java.util.Calendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class CalendarSerializer extends DateTimeSerializerBase<Calendar> {
    public static CalendarSerializer instance = new CalendarSerializer();

    public CalendarSerializer() {
        this(false, null);
    }

    public CalendarSerializer(boolean var1, DateFormat var2) {
        super(Calendar.class, var1, var2);
    }

    public CalendarSerializer withFormat(boolean var1, DateFormat var2) {
        return var1 ? new CalendarSerializer(true, null) : new CalendarSerializer(false, var2);
    }

    protected long _timestamp(Calendar var1) {
        return var1 == null ? 0L : var1.getTimeInMillis();
    }

    public void serialize(Calendar var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._useTimestamp) {
            var2.writeNumber(this._timestamp(var1));
        } else if (this._customFormat != null) {
            synchronized (this._customFormat) {
                var2.writeString(this._customFormat.format(var1));
            }
        } else {
            var3.defaultSerializeDateValue(var1.getTime(), var2);
        }
    }
}

