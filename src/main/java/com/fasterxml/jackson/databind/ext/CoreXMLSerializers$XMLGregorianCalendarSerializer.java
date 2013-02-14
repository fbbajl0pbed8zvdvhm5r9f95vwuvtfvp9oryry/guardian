package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.CalendarSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import java.lang.reflect.Type;
import javax.xml.datatype.XMLGregorianCalendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLSerializers$XMLGregorianCalendarSerializer extends StdSerializer<XMLGregorianCalendar> {
    public CoreXMLSerializers$XMLGregorianCalendarSerializer() {
        super(XMLGregorianCalendar.class);
    }

    public void serialize(XMLGregorianCalendar var1, JsonGenerator var2, SerializerProvider var3) {
        CalendarSerializer.instance.serialize(var1.toGregorianCalendar(), var2, var3);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return CalendarSerializer.instance.getSchema(var1, var2);
    }
}

