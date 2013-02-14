package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.util.EnumValues;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class EnumMapSerializer extends ContainerSerializer<EnumMap<? extends Enum<?>, ?>> implements ContextualSerializer {
    protected final boolean _staticTyping;
    protected final BeanProperty _property;
    protected final EnumValues _keyEnums;
    protected final JavaType _valueType;
    protected final JsonSerializer<Object> _valueSerializer;
    protected final TypeSerializer _valueTypeSerializer;

    public EnumMapSerializer(JavaType var1, boolean var2, EnumValues var3, TypeSerializer var4, JsonSerializer<Object> var5) {
        super(EnumMap.class, false);
        this._property = null;
        this._staticTyping = var2 || var1 != null && var1.isFinal();
        this._valueType = var1;
        this._keyEnums = var3;
        this._valueTypeSerializer = var4;
        this._valueSerializer = var5;
    }

    public EnumMapSerializer(EnumMapSerializer var1, BeanProperty var2, JsonSerializer<?> var3) {
        super(var1);
        this._property = var2;
        this._staticTyping = var1._staticTyping;
        this._valueType = var1._valueType;
        this._keyEnums = var1._keyEnums;
        this._valueTypeSerializer = var1._valueTypeSerializer;
        this._valueSerializer = var3;
    }

    public EnumMapSerializer _withValueTypeSerializer(TypeSerializer var1) {
        return new EnumMapSerializer(this._valueType, this._staticTyping, this._keyEnums, var1, this._valueSerializer);
    }

    public EnumMapSerializer withValueSerializer(BeanProperty var1, JsonSerializer<?> var2) {
        return this._property == var1 && var2 == this._valueSerializer ? this : new EnumMapSerializer(this, var1, var2);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        if (this._valueSerializer == null) {
            if (this._staticTyping) {
                return this.withValueSerializer(var2, var1.findValueSerializer(this._valueType, var2));
            }
        } else if (this._valueSerializer instanceof ContextualSerializer) {
            return this.withValueSerializer(var2, ((ContextualSerializer)this._valueSerializer).createContextual(var1, var2));
        }

        return this;
    }

    @Override
    public JavaType getContentType() {
        return this._valueType;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return this._valueSerializer;
    }

    public boolean isEmpty(EnumMap<? extends Enum<?>, ?> var1) {
        return var1 == null || var1.isEmpty();
    }

    public boolean hasSingleElement(EnumMap<? extends Enum<?>, ?> var1) {
        return var1.size() == 1;
    }

    public void serialize(EnumMap<? extends Enum<?>, ?> var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartObject();
        if (!var1.isEmpty()) {
            this.serializeContents(var1, var2, var3);
        }

        var2.writeEndObject();
    }

    public void serializeWithType(EnumMap<? extends Enum<?>, ?> var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForObject(var1, var2);
        if (!var1.isEmpty()) {
            this.serializeContents(var1, var2, var3);
        }

        var4.writeTypeSuffixForObject(var1, var2);
    }

    protected void serializeContents(EnumMap<? extends Enum<?>, ?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._valueSerializer != null) {
            this.serializeContentsUsing(var1, var2, var3, this._valueSerializer);
        } else {
            JsonSerializer var4 = null;
            Class var5 = null;
            EnumValues var6 = this._keyEnums;

            for (Entry var8 : var1.entrySet()) {
                Enum var9 = (Enum)var8.getKey();
                if (var6 == null) {
                    StdSerializer var10 = (StdSerializer)var3.findValueSerializer(var9.getDeclaringClass(), this._property);
                    var6 = ((EnumSerializer)var10).getEnumValues();
                }

                var2.writeFieldName(var6.serializedValueFor(var9));
                Object var15 = var8.getValue();
                if (var15 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    Class var11 = var15.getClass();
                    JsonSerializer var12;
                    if (var11 == var5) {
                        var12 = var4;
                    } else {
                        var12 = var3.findValueSerializer(var11, this._property);
                        var4 = var12;
                        var5 = var11;
                    }

                    try {
                        var12.serialize(var15, var2, var3);
                    } catch (Exception var14) {
                        this.wrapAndThrow(var3, var14, var1, ((Enum)var8.getKey()).name());
                    }
                }
            }
        }
    }

    protected void serializeContentsUsing(EnumMap<? extends Enum<?>, ?> var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        EnumValues var5 = this._keyEnums;

        for (Entry var7 : var1.entrySet()) {
            Enum var8 = (Enum)var7.getKey();
            if (var5 == null) {
                StdSerializer var9 = (StdSerializer)var3.findValueSerializer(var8.getDeclaringClass(), this._property);
                var5 = ((EnumSerializer)var9).getEnumValues();
            }

            var2.writeFieldName(var5.serializedValueFor(var8));
            Object var12 = var7.getValue();
            if (var12 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                try {
                    var4.serialize(var12, var2, var3);
                } catch (Exception var11) {
                    this.wrapAndThrow(var3, var11, var1, ((Enum)var7.getKey()).name());
                }
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("object", true);
        if (var2 instanceof ParameterizedType) {
            Type[] var4 = ((ParameterizedType)var2).getActualTypeArguments();
            if (var4.length == 2) {
                JavaType var5 = var1.constructType(var4[0]);
                JavaType var6 = var1.constructType(var4[1]);
                ObjectNode var7 = JsonNodeFactory.instance.objectNode();
                Class var8 = var5.getRawClass();

                for (Enum var12 : (Enum[])var8.getEnumConstants()) {
                    JsonSerializer var13 = var1.findValueSerializer(var6.getRawClass(), this._property);
                    JsonNode var14 = var13 instanceof SchemaAware ? ((SchemaAware)var13).getSchema(var1, null) : JsonSchema.getDefaultSchemaNode();
                    var7.put(var1.getConfig().getAnnotationIntrospector().findEnumValue(var12), var14);
                }

                var3.put("properties", var7);
            }
        }

        return var3;
    }
}

