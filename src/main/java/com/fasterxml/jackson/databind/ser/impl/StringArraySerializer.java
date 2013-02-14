package com.fasterxml.jackson.databind.ser.impl;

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
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.ArraySerializerBase;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class StringArraySerializer extends ArraySerializerBase<String[]> implements ContextualSerializer {
    private static final JavaType VALUE_TYPE = TypeFactory.defaultInstance().uncheckedSimpleType(String.class);
    public static final StringArraySerializer instance = new StringArraySerializer();
    protected final JsonSerializer<Object> _elementSerializer;

    protected StringArraySerializer() {
        super(String[].class, null);
        this._elementSerializer = null;
    }

    public StringArraySerializer(StringArraySerializer var1, BeanProperty var2, JsonSerializer<?> var3) {
        super(var1, var2);
        this._elementSerializer = var3;
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return this;
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        JsonSerializer var3 = this._elementSerializer;
        if (var3 == null) {
            var3 = var1.findValueSerializer(String.class, var2);
        } else if (var3 instanceof ContextualSerializer) {
            var3 = ((ContextualSerializer)var3).createContextual(var1, var2);
        }

        if (this.isDefaultSerializer(var3)) {
            var3 = null;
        }

        return var3 == this._elementSerializer ? this : new StringArraySerializer(this, var2, var3);
    }

    @Override
    public JavaType getContentType() {
        return VALUE_TYPE;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return this._elementSerializer;
    }

    public boolean isEmpty(String[] var1) {
        return var1 == null || var1.length == 0;
    }

    public boolean hasSingleElement(String[] var1) {
        return var1.length == 1;
    }

    public void serializeContents(String[] var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = var1.length;
        if (var4 != 0) {
            if (this._elementSerializer != null) {
                this.serializeContentsSlow(var1, var2, var3, this._elementSerializer);
            } else {
                for (int var5 = 0; var5 < var4; var5++) {
                    String var6 = var1[var5];
                    if (var6 == null) {
                        var2.writeNull();
                    } else {
                        var2.writeString(var1[var5]);
                    }
                }
            }
        }
    }

    private void serializeContentsSlow(String[] var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        int var5 = 0;

        for (int var6 = var1.length; var5 < var6; var5++) {
            String var7 = var1[var5];
            if (var7 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                var4.serialize(var1[var5], var2, var3);
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        var3.put("items", this.createSchemaNode("string"));
        return var3;
    }
}

