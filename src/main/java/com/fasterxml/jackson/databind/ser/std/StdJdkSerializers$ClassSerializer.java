package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class StdJdkSerializers$ClassSerializer extends StdScalarSerializer<Class<?>> {
    public StdJdkSerializers$ClassSerializer() {
        super(Class.class, false);
    }

    public void serialize(Class<?> var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeString(var1.getName());
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string", true);
    }
}

