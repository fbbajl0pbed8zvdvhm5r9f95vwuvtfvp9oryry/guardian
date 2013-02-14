package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import java.sql.Timestamp;
import java.text.DateFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class DateDeserializers$TimestampDeserializer extends DateDeserializers$DateBasedDeserializer<Timestamp> {
    public DateDeserializers$TimestampDeserializer() {
        super(Timestamp.class);
    }

    public DateDeserializers$TimestampDeserializer(DateDeserializers$TimestampDeserializer var1, DateFormat var2, String var3) {
        super(var1, var2, var3);
    }

    protected DateDeserializers$TimestampDeserializer withDateFormat(DateFormat var1, String var2) {
        return new DateDeserializers$TimestampDeserializer(this, var1, var2);
    }

    public Timestamp deserialize(JsonParser var1, DeserializationContext var2) {
        return new Timestamp(this._parseDate(var1, var2).getTime());
    }
}

