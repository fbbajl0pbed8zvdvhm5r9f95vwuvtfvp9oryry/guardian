package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import java.text.DateFormat;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DateDeserializers$DateDeserializer extends DateDeserializers$DateBasedDeserializer<Date> {
    public DateDeserializers$DateDeserializer() {
        super(Date.class);
    }

    public DateDeserializers$DateDeserializer(DateDeserializers$DateDeserializer var1, DateFormat var2, String var3) {
        super(var1, var2, var3);
    }

    protected DateDeserializers$DateDeserializer withDateFormat(DateFormat var1, String var2) {
        return new DateDeserializers$DateDeserializer(this, var1, var2);
    }

    public Date deserialize(JsonParser var1, DeserializationContext var2) {
        return this._parseDate(var1, var2);
    }
}

