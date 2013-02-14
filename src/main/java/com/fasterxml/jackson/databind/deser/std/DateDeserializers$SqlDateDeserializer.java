package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import java.sql.Date;
import java.text.DateFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DateDeserializers$SqlDateDeserializer extends DateDeserializers$DateBasedDeserializer<Date> {
    public DateDeserializers$SqlDateDeserializer() {
        super(Date.class);
    }

    public DateDeserializers$SqlDateDeserializer(DateDeserializers$SqlDateDeserializer var1, DateFormat var2, String var3) {
        super(var1, var2, var3);
    }

    protected DateDeserializers$SqlDateDeserializer withDateFormat(DateFormat var1, String var2) {
        return new DateDeserializers$SqlDateDeserializer(this, var1, var2);
    }

    public Date deserialize(JsonParser var1, DeserializationContext var2) {
        java.util.Date var3 = this._parseDate(var1, var2);
        return var3 == null ? null : new Date(var3.getTime());
    }
}

