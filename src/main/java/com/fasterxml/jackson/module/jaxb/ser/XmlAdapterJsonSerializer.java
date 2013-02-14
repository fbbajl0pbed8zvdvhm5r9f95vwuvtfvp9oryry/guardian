package com.fasterxml.jackson.module.jaxb.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import com.fasterxml.jackson.databind.type.TypeFactory;
import java.io.IOException;
import java.lang.reflect.Type;
import javax.xml.bind.annotation.adapters.XmlAdapter;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class XmlAdapterJsonSerializer extends StdSerializer<Object> implements SchemaAware, ContextualSerializer {
    protected final XmlAdapter<?, Object> _xmlAdapter;
    protected final JavaType _valueType;
    protected final JsonSerializer<Object> _serializer;

    public XmlAdapterJsonSerializer(XmlAdapter<?, ?> var1) {
        this(var1, null, null);
    }

    protected XmlAdapterJsonSerializer(XmlAdapter<?, Object> var1, JavaType var2, JsonSerializer<Object> var3) {
        super(Object.class);
        this._xmlAdapter = var1;
        this._valueType = var2;
        this._serializer = var3;
    }

    @Override
    public JsonSerializer<Object> createContextual(SerializerProvider var1, BeanProperty var2) {
        TypeFactory var3 = var1.getConfig().getTypeFactory();
        JavaType var4 = var3.constructType(this._xmlAdapter.getClass());
        JavaType[] var5 = var3.findTypeParameters(var4, XmlAdapter.class);
        JavaType var6;
        if (var5 != null && var5.length >= 2) {
            var6 = var5[0];
            JavaType var7 = var5[1];
            if (var7 != null && var7.getRawClass() == var6.getRawClass()) {
                throw new IllegalArgumentException("Can not yet support 'identity' adapters");
            }
        } else {
            var6 = TypeFactory.unknownType();
        }

        JsonSerializer var8 = var1.findValueSerializer(var6, var2);
        return new XmlAdapterJsonSerializer(this._xmlAdapter, var6, var8);
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Object var4;
        try {
            var4 = this._xmlAdapter.marshal(var1);
        } catch (IOException var6) {
            throw var6;
        } catch (Exception var7) {
            throw new JsonMappingException("Unable to marshal: " + var7.getMessage(), var7);
        }

        if (var4 == null) {
            var3.defaultSerializeNull(var2);
        } else {
            this._checkSerializer();
            this._serializer.serialize(var4, var2, var3);
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        this._checkSerializer();
        return this._serializer instanceof SchemaAware ? ((SchemaAware)this._serializer).getSchema(var1, null) : JsonSchema.getDefaultSchemaNode();
    }

    private final void _checkSerializer() {
        if (this._serializer == null) {
            throw new IllegalStateException(
                "No serializer assigned for XmlAdapterJsonDeserializer (" + this._xmlAdapter.getClass().getName() + "): resolve() not called?"
            );
        }
    }
}

