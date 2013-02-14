package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class StdArraySerializers$ByteArraySerializer extends StdSerializer<byte[]> {
    public StdArraySerializers$ByteArraySerializer() {
        super(byte[].class);
    }

    public boolean isEmpty(byte[] var1) {
        return var1 == null || var1.length == 0;
    }

    public void serialize(byte[] var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeBinary(var1);
    }

    public void serializeWithType(byte[] var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForScalar(var1, var2);
        var2.writeBinary(var1);
        var4.writeTypeSuffixForScalar(var1, var2);
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        ObjectNode var4 = this.createSchemaNode("string");
        var3.put("items", var4);
        return var3;
    }
}

