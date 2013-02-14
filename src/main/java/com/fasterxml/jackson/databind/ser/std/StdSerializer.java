package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsonschema.SchemaAware;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Type;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class StdSerializer<T> extends JsonSerializer<T> implements SchemaAware {
    protected final Class<T> _handledType;

    public StdSerializer(Class<T> var1) {
        this._handledType = var1;
    }

    protected StdSerializer(JavaType var1) {
        this._handledType = (Class<T>)var1.getRawClass();
    }

    public StdSerializer(Class<?> var1, boolean var2) {
        this._handledType = var1;
    }

    @Override
    public final Class<T> handledType() {
        return this._handledType;
    }

    @Override
    public abstract void serialize(T object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);

    @Override
    public JsonNode getSchema(SerializerProvider var1, Type var2) {
        return this.createSchemaNode("string");
    }

    protected ObjectNode createObjectNode() {
        return JsonNodeFactory.instance.objectNode();
    }

    protected ObjectNode createSchemaNode(String var1) {
        ObjectNode var2 = this.createObjectNode();
        var2.put("type", var1);
        return var2;
    }

    protected ObjectNode createSchemaNode(String var1, boolean var2) {
        ObjectNode var3 = this.createSchemaNode(var1);
        if (!var2) {
            var3.put("required", !var2);
        }

        return var3;
    }

    public void wrapAndThrow(SerializerProvider var1, Throwable var2, Object var3, String var4) {
        while (var2 instanceof InvocationTargetException && var2.getCause() != null) {
            var2 = var2.getCause();
        }

        if (var2 instanceof Error) {
            throw (Error)var2;
        }

        boolean var5 = var1 == null || var1.isEnabled(SerializationFeature.WRAP_EXCEPTIONS);
        if (var2 instanceof IOException) {
            if (!var5 || !(var2 instanceof JsonMappingException)) {
                throw (IOException)var2;
            }
        } else if (!var5 && var2 instanceof RuntimeException) {
            throw (RuntimeException)var2;
        }

        throw JsonMappingException.wrapWithPath(var2, var3, var4);
    }

    public void wrapAndThrow(SerializerProvider var1, Throwable var2, Object var3, int var4) {
        while (var2 instanceof InvocationTargetException && var2.getCause() != null) {
            var2 = var2.getCause();
        }

        if (var2 instanceof Error) {
            throw (Error)var2;
        }

        boolean var5 = var1 == null || var1.isEnabled(SerializationFeature.WRAP_EXCEPTIONS);
        if (var2 instanceof IOException) {
            if (!var5 || !(var2 instanceof JsonMappingException)) {
                throw (IOException)var2;
            }
        } else if (!var5 && var2 instanceof RuntimeException) {
            throw (RuntimeException)var2;
        }

        throw JsonMappingException.wrapWithPath(var2, var3, var4);
    }

    protected boolean isDefaultSerializer(JsonSerializer<?> var1) {
        return var1 != null && var1.getClass().getAnnotation(JacksonStdImpl.class) != null;
    }
}

