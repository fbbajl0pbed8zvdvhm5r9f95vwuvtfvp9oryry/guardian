package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class DateSerializer extends DateTimeSerializerBase<Date> {
    public static DateSerializer instance = new DateSerializer();

    public DateSerializer() {
        this(false, null);
    }

    public DateSerializer(boolean var1, DateFormat var2) {
        super(Date.class, var1, var2);
    }

    public DateSerializer withFormat(boolean var1, DateFormat var2) {
        return var1 ? new DateSerializer(true, null) : new DateSerializer(false, var2);
    }

    protected long _timestamp(Date var1) {
        return var1 == null ? 0L : var1.getTime();
    }

    public void serialize(Date var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._useTimestamp) {
            var2.writeNumber(this._timestamp(var1));
        } else if (this._customFormat != null) {
            synchronized (this._customFormat) {
                var2.writeString(this._customFormat.format(var1));
            }
        } else {
            var3.defaultSerializeDateValue(var1, var2);
        }
    }
}

