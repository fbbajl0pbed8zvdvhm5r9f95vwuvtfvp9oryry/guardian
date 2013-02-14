package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.lang.reflect.Type;
import java.util.Date;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdKeySerializer extends StdSerializer<Object> {
    static final StdKeySerializer instace = new StdKeySerializer();

    public StdKeySerializer() {
        super(Object.class);
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        if (var1 instanceof Date) {
            var3.defaultSerializeDateKey((Date)var1, var2);
        } else {
            var2.writeFieldName(var1.toString());
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string");
    }
}

