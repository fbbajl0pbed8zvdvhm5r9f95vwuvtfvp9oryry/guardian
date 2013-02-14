package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class ToStringSerializer extends StdSerializer<Object> {
    public static final ToStringSerializer instance = new ToStringSerializer();

    public ToStringSerializer() {
        super(Object.class);
    }

    @Override
    public boolean isEmpty(Object var1) {
        if (var1 == null) {
            return true;
        }

        String var2 = var1.toString();
        return var2 == null || var2.length() == 0;
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeString(var1.toString());
    }

    @Override
    public void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForScalar(var1, var2);
        this.serialize(var1, var2, var3);
        var4.writeTypeSuffixForScalar(var1, var2);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string", true);
    }
}

