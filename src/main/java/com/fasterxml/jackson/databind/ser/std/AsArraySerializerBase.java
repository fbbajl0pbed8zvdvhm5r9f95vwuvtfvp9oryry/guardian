package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap$SerializerAndMapResult;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AsArraySerializerBase<T> extends ContainerSerializer<T> implements ContextualSerializer {
    protected final boolean _staticTyping;
    protected final JavaType _elementType;
    protected final TypeSerializer _valueTypeSerializer;
    protected final JsonSerializer<Object> _elementSerializer;
    protected final BeanProperty _property;
    protected PropertySerializerMap _dynamicSerializers;

    public AsArraySerializerBase(Class<?> var1, JavaType var2, boolean var3, TypeSerializer var4, BeanProperty var5, JsonSerializer<Object> var6) {
        super(var1, false);
        this._elementType = var2;
        this._staticTyping = var3 || var2 != null && var2.isFinal();
        this._valueTypeSerializer = var4;
        this._property = var5;
        this._elementSerializer = var6;
        this._dynamicSerializers = PropertySerializerMap.emptyMap();
    }

    public AsArraySerializerBase(AsArraySerializerBase<?> var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1);
        this._elementType = var1._elementType;
        this._staticTyping = var1._staticTyping;
        this._valueTypeSerializer = var3;
        this._property = var1._property;
        this._elementSerializer = var4;
        this._dynamicSerializers = var1._dynamicSerializers;
    }

    public abstract AsArraySerializerBase<T> withResolved(BeanProperty beanProperty, TypeSerializer typeSerializer, JsonSerializer<?> jsonSerializer);

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        TypeSerializer var3 = this._valueTypeSerializer;
        if (var3 != null) {
            var3 = var3.forProperty(var2);
        }

        JsonSerializer var4 = this._elementSerializer;
        if (var4 == null) {
            if (this._staticTyping && this._elementType != null) {
                var4 = var1.findValueSerializer(this._elementType, var2);
            }
        } else if (var4 instanceof ContextualSerializer) {
            var4 = ((ContextualSerializer)var4).createContextual(var1, var2);
        }

        return var4 == this._elementSerializer && var2 == this._property && this._valueTypeSerializer == var3 ? this : this.withResolved(var2, var3, var4);
    }

    @Override
    public JavaType getContentType() {
        return this._elementType;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return this._elementSerializer;
    }

    @Override
    public final void serialize(T var1, JsonGenerator var2, SerializerProvider var3) {
        if (var3.isEnabled(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED) && this.hasSingleElement((T)var1)) {
            this.serializeContents((T)var1, var2, var3);
        } else {
            var2.writeStartArray();
            this.serializeContents((T)var1, var2, var3);
            var2.writeEndArray();
        }
    }

    @Override
    public final void serializeWithType(T var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForArray(var1, var2);
        this.serializeContents((T)var1, var2, var3);
        var4.writeTypeSuffixForArray(var1, var2);
    }

    protected abstract void serializeContents(T object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        JavaType var4 = null;
        if (var2 != null) {
            JavaType var5 = var1.constructType(var2);
            var4 = var5.getContentType();
            if (var4 == null && var2 instanceof ParameterizedType) {
                Type[] var6 = ((ParameterizedType)var2).getActualTypeArguments();
                if (var6.length == 1) {
                    var4 = var1.constructType(var6[0]);
                }
            }
        }

        if (var4 == null && this._elementType != null) {
            var4 = this._elementType;
        }

        if (var4 != null) {
            JsonNode var7 = null;
            if (var4.getRawClass() != Object.class) {
                JsonSerializer var8 = var1.findValueSerializer(var4, this._property);
                if (var8 instanceof SchemaAware) {
                    var7 = ((SchemaAware)var8).getSchema(var1, null);
                }
            }

            if (var7 == null) {
                var7 = JsonSchema.getDefaultSchemaNode();
            }

            var3.put("items", var7);
        }

        return var3;
    }

    protected final JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, Class<?> var2, SerializerProvider var3) {
        PropertySerializerMap$SerializerAndMapResult var4 = var1.findAndAddSerializer(var2, var3, this._property);
        if (var1 != var4.map) {
            this._dynamicSerializers = var4.map;
        }

        return var4.serializer;
    }

    protected final JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, JavaType var2, SerializerProvider var3) {
        PropertySerializerMap$SerializerAndMapResult var4 = var1.findAndAddSerializer(var2, var3, this._property);
        if (var1 != var4.map) {
            this._dynamicSerializers = var4.map;
        }

        return var4.serializer;
    }
}

