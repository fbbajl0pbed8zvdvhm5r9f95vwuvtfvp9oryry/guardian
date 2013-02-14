package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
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
public final class StdArraySerializers$LongArraySerializer extends StdArraySerializers$TypedPrimitiveArraySerializer<long[]> {
    private static final JavaType VALUE_TYPE = TypeFactory.defaultInstance().uncheckedSimpleType(long.class);

    public StdArraySerializers$LongArraySerializer() {
        super(long[].class);
    }

    public StdArraySerializers$LongArraySerializer(StdArraySerializers$LongArraySerializer var1, BeanProperty var2, TypeSerializer var3) {
        super(var1, var2, var3);
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new StdArraySerializers$LongArraySerializer(this, this._property, var1);
    }

    @Override
    public JavaType getContentType() {
        return VALUE_TYPE;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return null;
    }

    public boolean isEmpty(long[] var1) {
        return var1 == null || var1.length == 0;
    }

    public boolean hasSingleElement(long[] var1) {
        return var1.length == 1;
    }

    public void serializeContents(long[] var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._valueTypeSerializer != null) {
            int var6 = 0;

            for (int var7 = var1.length; var6 < var7; var6++) {
                this._valueTypeSerializer.writeTypePrefixForScalar(null, var2, long.class);
                var2.writeNumber(var1[var6]);
                this._valueTypeSerializer.writeTypeSuffixForScalar(null, var2);
            }
        } else {
            int var4 = 0;

            for (int var5 = var1.length; var4 < var5; var4++) {
                var2.writeNumber(var1[var4]);
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        var3.put("items", this.createSchemaNode("number", true));
        return var3;
    }
}

