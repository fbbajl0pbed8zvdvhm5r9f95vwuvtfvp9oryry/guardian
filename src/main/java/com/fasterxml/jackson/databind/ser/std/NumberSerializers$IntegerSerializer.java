package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class NumberSerializers$IntegerSerializer extends NonTypedScalarSerializerBase<Integer> {
    public NumberSerializers$IntegerSerializer() {
        super(Integer.class);
    }

    public void serialize(Integer var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeNumber(var1);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("integer", true);
    }
}

