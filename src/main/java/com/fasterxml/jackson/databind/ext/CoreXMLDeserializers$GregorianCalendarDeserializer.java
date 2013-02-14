package com.fasterxml.jackson.databind.ext;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.deser.std.StdScalarDeserializer;
import java.util.Date;
import java.util.GregorianCalendar;
import javax.xml.datatype.XMLGregorianCalendar;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class CoreXMLDeserializers$GregorianCalendarDeserializer extends StdScalarDeserializer<XMLGregorianCalendar> {
    public CoreXMLDeserializers$GregorianCalendarDeserializer() {
        super(XMLGregorianCalendar.class);
    }

    public XMLGregorianCalendar deserialize(JsonParser var1, DeserializationContext var2) {
        Date var3 = this._parseDate(var1, var2);
        if (var3 == null) {
            return null;
        }

        GregorianCalendar var4 = new GregorianCalendar();
        var4.setTime(var3);
        return CoreXMLDeserializers._dataTypeFactory.newXMLGregorianCalendar(var4);
    }
}

