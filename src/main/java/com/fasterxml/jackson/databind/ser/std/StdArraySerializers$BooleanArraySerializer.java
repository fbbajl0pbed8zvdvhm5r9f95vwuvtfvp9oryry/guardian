package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public final class StdArraySerializers$BooleanArraySerializer extends ArraySerializerBase<boolean[]> {
    private static final JavaType VALUE_TYPE = TypeFactory.defaultInstance().uncheckedSimpleType(Boolean.class);

    public StdArraySerializers$BooleanArraySerializer() {
        super(boolean[].class, null);
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return this;
    }

    @Override
    public JavaType getContentType() {
        return VALUE_TYPE;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return null;
    }

    public boolean isEmpty(boolean[] var1) {
        return var1 == null || var1.length == 0;
    }

    public boolean hasSingleElement(boolean[] var1) {
        return var1.length == 1;
    }

    public void serializeContents(boolean[] var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = 0;

        for (int var5 = var1.length; var4 < var5; var4++) {
            var2.writeBoolean(var1[var4]);
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        var3.put("items", this.createSchemaNode("boolean"));
        return var3;
    }
}

