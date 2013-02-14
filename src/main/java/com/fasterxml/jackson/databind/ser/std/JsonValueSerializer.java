package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsonschema.JsonSchema;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContextualSerializer;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class JsonValueSerializer extends StdSerializer<Object> implements SchemaAware, ContextualSerializer {
    protected final Method _accessorMethod;
    protected final JsonSerializer<Object> _valueSerializer;
    protected final BeanProperty _property;
    protected final boolean _forceTypeInformation;

    public JsonValueSerializer(Method var1, JsonSerializer<Object> var2) {
        super(Object.class);
        this._accessorMethod = var1;
        this._valueSerializer = var2;
        this._property = null;
        this._forceTypeInformation = true;
    }

    public JsonValueSerializer(JsonValueSerializer var1, BeanProperty var2, JsonSerializer<?> var3, boolean var4) {
        super(Object.class);
        this._accessorMethod = var1._accessorMethod;
        this._valueSerializer = var3;
        this._property = var2;
        this._forceTypeInformation = var4;
    }

    public JsonValueSerializer withResolved(BeanProperty var1, JsonSerializer<?> var2, boolean var3) {
        return this._property == var1 && this._valueSerializer == var2 && var3 == this._forceTypeInformation
            ? this
            : new JsonValueSerializer(this, var1, var2, var3);
    }

    @Override
    public JsonSerializer<?> createContextual(SerializerProvider var1, BeanProperty var2) {
        JsonSerializer var3 = this._valueSerializer;
        if (var3 == null) {
            if (var1.isEnabled(MapperFeature.USE_STATIC_TYPING) || Modifier.isFinal(this._accessorMethod.getReturnType().getModifiers())) {
                JavaType var4 = var1.constructType(this._accessorMethod.getGenericReturnType());
                var3 = var1.findTypedValueSerializer(var4, false, this._property);
                boolean var5 = this.isNaturalTypeWithStdHandling(var4.getRawClass(), var3);
                return this.withResolved(var2, var3, var5);
            }
        } else if (var3 instanceof ContextualSerializer) {
            var3 = ((ContextualSerializer)var3).createContextual(var1, var2);
            return this.withResolved(var2, var3, this._forceTypeInformation);
        }

        return this;
    }

    @Override
    public void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        try {
            Object var4 = this._accessorMethod.invoke(var1);
            if (var4 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                JsonSerializer var9 = this._valueSerializer;
                if (var9 == null) {
                    Class var6 = var4.getClass();
                    var9 = var3.findTypedValueSerializer(var6, true, this._property);
                }

                var9.serialize(var4, var2, var3);
            }
        } catch (IOException var7) {
            throw var7;
        } catch (Exception var8) {
            Throwable var5 = var8;

            while (var5 instanceof InvocationTargetException && var5.getCause() != null) {
                var5 = var5.getCause();
            }

            if (var5 instanceof Error) {
                throw (Error)var5;
            } else {
                throw JsonMappingException.wrapWithPath(var5, var1, this._accessorMethod.getName() + "()");
            }
        }
    }

    @Override
    public void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        Object var5 = null;

        try {
            var5 = this._accessorMethod.invoke(var1);
            if (var5 == null) {
                var3.defaultSerializeNull(var2);
            } else {
                JsonSerializer var6 = this._valueSerializer;
                if (var6 != null) {
                    if (this._forceTypeInformation) {
                        var4.writeTypePrefixForScalar(var1, var2);
                    }

                    var6.serializeWithType(var5, var2, var3, var4);
                    if (this._forceTypeInformation) {
                        var4.writeTypeSuffixForScalar(var1, var2);
                    }
                } else {
                    Class var12 = var5.getClass();
                    var6 = var3.findTypedValueSerializer(var12, true, this._property);
                    var6.serialize(var5, var2, var3);
                }
            }
        } catch (IOException var8) {
            throw var8;
        } catch (Exception var9) {
            Throwable var7 = var9;

            while (var7 instanceof InvocationTargetException && var7.getCause() != null) {
                var7 = var7.getCause();
            }

            if (var7 instanceof Error) {
                throw (Error)var7;
            } else {
                throw JsonMappingException.wrapWithPath(var7, var1, this._accessorMethod.getName() + "()");
            }
        }
    }

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this._valueSerializer instanceof SchemaAware ? ((SchemaAware)this._valueSerializer).getSchema(var1, null) : JsonSchema.getDefaultSchemaNode();
    }

    protected boolean isNaturalTypeWithStdHandling(Class<?> var1, JsonSerializer<?> var2) {
        if (var1.isPrimitive()) {
            if (var1 != int.class && var1 != boolean.class && var1 != double.class) {
                return false;
            }
        } else if (var1 != String.class && var1 != Integer.class && var1 != Boolean.class && var1 != Double.class) {
            return false;
        }

        return this.isDefaultSerializer(var2);
    }

    @Override
    public String toString() {
        return "(@JsonValue serializer for method " + this._accessorMethod.getDeclaringClass() + "#" + this._accessorMethod.getName() + ")";
    }
}

