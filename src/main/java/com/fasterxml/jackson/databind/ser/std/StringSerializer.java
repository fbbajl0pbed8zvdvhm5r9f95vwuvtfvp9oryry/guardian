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
public final class StringSerializer extends NonTypedScalarSerializerBase<String> {
    public StringSerializer() {
        super(String.class);
    }

    public boolean isEmpty(String var1) {
        return var1 == null || var1.length() == 0;
    }

    public void serialize(String var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeString(var1);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string", true);
    }
}

