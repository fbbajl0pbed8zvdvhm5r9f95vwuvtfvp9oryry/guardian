package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap;
import com.fasterxml.jackson.databind.ser.impl.PropertySerializerMap$SerializerAndMapResult;
import com.fasterxml.jackson.databind.type.ArrayType;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class ObjectArraySerializer extends ArraySerializerBase<Object[]> implements ContextualSerializer {
    protected final boolean _staticTyping;
    protected final JavaType _elementType;
    protected final TypeSerializer _valueTypeSerializer;
    protected JsonSerializer<Object> _elementSerializer;
    protected PropertySerializerMap _dynamicSerializers;

    public ObjectArraySerializer(JavaType var1, boolean var2, TypeSerializer var3, JsonSerializer<Object> var4) {
        super(Object[].class, null);
        this._elementType = var1;
        this._staticTyping = var2;
        this._valueTypeSerializer = var3;
        this._dynamicSerializers = PropertySerializerMap.emptyMap();
        this._elementSerializer = var4;
    }

    public ObjectArraySerializer(ObjectArraySerializer var1, TypeSerializer var2) {
        super(var1);
        this._elementType = var1._elementType;
        this._valueTypeSerializer = var2;
        this._staticTyping = var1._staticTyping;
        this._dynamicSerializers = var1._dynamicSerializers;
        this._elementSerializer = var1._elementSerializer;
    }

    public ObjectArraySerializer(ObjectArraySerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2);
        this._elementType = var1._elementType;
        this._valueTypeSerializer = var3;
        this._staticTyping = var1._staticTyping;
        this._dynamicSerializers = var1._dynamicSerializers;
        this._elementSerializer = var4;
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new ObjectArraySerializer(this._elementType, this._staticTyping, var1, this._elementSerializer);
    }

    public ObjectArraySerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return this._property == var1 && var3 == this._elementSerializer && this._valueTypeSerializer == var2
            ? this
            : new ObjectArraySerializer(this, var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        TypeSerializer var3 = this._valueTypeSerializer;
        if (var3 != null) {
            var3 = var3.forProperty(var2);
        }

        JsonSerializer var4 = this._elementSerializer;
        if (var4 == null) {
            if (this._staticTyping) {
                var4 = var1.findValueSerializer(this._elementType, var2);
            }
        } else if (var4 instanceof ContextualSerializer) {
            var4 = ((ContextualSerializer)this._elementSerializer).createContextual(var1, var2);
        }

        return this.withResolved(var2, var3, var4);
    }

    @Override
    public JavaType getContentType() {
        return this._elementType;
    }

    @Override
    public JsonSerializer<?> getContentSerializer() {
        return this._elementSerializer;
    }

    public boolean isEmpty(Object[] var1) {
        return var1 == null || var1.length == 0;
    }

    public boolean hasSingleElement(Object[] var1) {
        return var1.length == 1;
    }

    public void serializeContents(Object[] var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = var1.length;
        if (var4 != 0) {
            if (this._elementSerializer != null) {
                this.serializeContentsUsing(var1, var2, var3, this._elementSerializer);
            } else if (this._valueTypeSerializer != null) {
                this.serializeTypedContents(var1, var2, var3);
            } else {
                int var5 = 0;
                Object var6 = null;

                try {
                    PropertySerializerMap var7 = this._dynamicSerializers;

                    while (var5 < var4) {
                        var6 = var1[var5];
                        if (var6 == null) {
                            var3.defaultSerializeNull(var2);
                        } else {
                            Class var12 = var6.getClass();
                            JsonSerializer var9 = var7.serializerFor(var12);
                            if (var9 == null) {
                                if (this._elementType.hasGenericTypes()) {
                                    var9 = this._findAndAddDynamic(var7, var3.constructSpecializedType(this._elementType, var12), var3);
                                } else {
                                    var9 = this._findAndAddDynamic(var7, var12, var3);
                                }
                            }

                            var9.serialize(var6, var2, var3);
                        }

                        var5++;
                    }
                } catch (IOException var10) {
                    throw var10;
                } catch (Exception var11) {
                    Throwable var8 = var11;

                    while (var8 instanceof InvocationTargetException && var8.getCause() != null) {
                        var8 = var8.getCause();
                    }

                    if (var8 instanceof Error) {
                        throw (Error)var8;
                    } else {
                        throw JsonMappingException.wrapWithPath(var8, var6, var5);
                    }
                }
            }
        }
    }

    public void serializeContentsUsing(Object[] var1, JsonGenerator var2, SerializerProvider var3, JsonSerializer<Object> var4) {
        int var5 = var1.length;
        TypeSerializer var6 = this._valueTypeSerializer;
        int var7 = 0;
        Object var8 = null;

        try {
            for (; var7 < var5; var7++) {
                var8 = var1[var7];
                if (var8 == null) {
                    var3.defaultSerializeNull(var2);
                } else if (var6 == null) {
                    var4.serialize(var8, var2, var3);
                } else {
                    var4.serializeWithType(var8, var2, var3, var6);
                }
            }
        } catch (IOException var11) {
            throw var11;
        } catch (Exception var12) {
            Throwable var10 = var12;

            while (var10 instanceof InvocationTargetException && var10.getCause() != null) {
                var10 = var10.getCause();
            }

            if (var10 instanceof Error) {
                throw (Error)var10;
            } else {
                throw JsonMappingException.wrapWithPath(var10, var8, var7);
            }
        }
    }

    public void serializeTypedContents(Object[] var1, JsonGenerator var2, SerializerProvider var3) {
        int var4 = var1.length;
        TypeSerializer var5 = this._valueTypeSerializer;
        int var6 = 0;
        Object var7 = null;

        try {
            PropertySerializerMap var8 = this._dynamicSerializers;

            while (var6 < var4) {
                var7 = var1[var6];
                if (var7 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    Class var13 = var7.getClass();
                    JsonSerializer var10 = var8.serializerFor(var13);
                    if (var10 == null) {
                        var10 = this._findAndAddDynamic(var8, var13, var3);
                    }

                    var10.serializeWithType(var7, var2, var3, var5);
                }

                var6++;
            }
        } catch (IOException var11) {
            throw var11;
        } catch (Exception var12) {
            Throwable var9 = var12;

            while (var9 instanceof InvocationTargetException && var9.getCause() != null) {
                var9 = var9.getCause();
            }

            if (var9 instanceof Error) {
                throw (Error)var9;
            } else {
                throw JsonMappingException.wrapWithPath(var9, var7, var6);
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        ObjectNode var3 = this.createSchemaNode("array", true);
        if (var2 != null) {
            JavaType var4 = var1.constructType(var2);
            if (var4.isArrayType()) {
                Class var5 = ((ArrayType)var4).getContentType().getRawClass();
                if (var5 == Object.class) {
                    var3.put("items", JsonSchema.getDefaultSchemaNode());
                } else {
                    JsonSerializer var6 = var1.findValueSerializer(var5, this._property);
                    JsonNode var7 = var6 instanceof SchemaAware ? ((SchemaAware)var6).getSchema(var1, null) : JsonSchema.getDefaultSchemaNode();
                    var3.put("items", var7);
                }
            }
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

