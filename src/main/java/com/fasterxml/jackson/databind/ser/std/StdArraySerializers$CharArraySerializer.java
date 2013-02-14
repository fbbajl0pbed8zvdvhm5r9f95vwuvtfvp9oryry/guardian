package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class StdArraySerializers$CharArraySerializer extends StdSerializer<char[]> {
    public StdArraySerializers$CharArraySerializer() {
        super(char[].class);
    }

    public boolean isEmpty(char[] var1) {
        return var1 == null || var1.length == 0;
    }

    public void serialize(char[] var1, JsonGenerator var2, SerializerProvider var3) {
        if (var3.isEnabled(SerializationFeature.WRITE_CHAR_ARRAYS_AS_JSON_ARRAYS)) {
            var2.writeStartArray();
            this._writeArrayContents(var2, var1);
            var2.writeEndArray();
        } else {
            var2.writeString(var1, 0, var1.length);
        }
    }

    public void serializeWithType(char[] var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        if (var3.isEnabled(SerializationFeature.WRITE_CHAR_ARRAYS_AS_JSON_ARRAYS)) {
            var4.writeTypePrefixForArray(var1, var2);
            this._writeArrayContents(var2, var1);
            var4.writeTypeSuffixForArray(var1, var2);
        } else {
            var4.writeTypePrefixForScalar(var1, var2);
            var2.writeString(var1, 0, var1.length);
            var4.writeTypeSuffixForScalar(var1, var2);
        }
    }

    private final void _writeArrayContents(JsonGenerator var1, char[] var2) {
        int var3 = 0;

        for (int var4 = var2.length; var3 < var4; var3++) {
            var1.writeString(var2, var3, 1);
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        ObjectNode var4 = this.createSchemaNode("string");
        var4.put("type", "string");
        var3.put("items", var4);
        return var3;
    }
}

