package com.fasterxml.jackson.databind.deser;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.introspect.AnnotatedMethod;
import java.io.IOException;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class SettableAnyProperty {
    protected final BeanProperty _property;
    protected final Method _setter;
    protected final JavaType _type;
    protected JsonDeserializer<Object> _valueDeserializer;

    public SettableAnyProperty(BeanProperty var1, AnnotatedMethod var2, JavaType var3, JsonDeserializer<Object> var4) {
        this(var1, var2.getAnnotated(), var3, var4);
    }

    public SettableAnyProperty(BeanProperty var1, Method var2, JavaType var3, JsonDeserializer<Object> var4) {
        this._property = var1;
        this._type = var3;
        this._setter = var2;
        this._valueDeserializer = var4;
    }

    public SettableAnyProperty withValueDeserializer(JsonDeserializer<Object> var1) {
        return new SettableAnyProperty(this._property, this._setter, this._type, var1);
    }

    public BeanProperty getProperty() {
        return this._property;
    }

    public boolean hasValueDeserializer() {
        return this._valueDeserializer != null;
    }

    public JavaType getType() {
        return this._type;
    }

    public final void deserializeAndSet(JsonParser var1, DeserializationContext var2, Object var3, String var4) {
        this.set(var3, var4, this.deserialize(var1, var2));
    }

    public final Object deserialize(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        return var3 == JsonToken.VALUE_NULL ? null : this._valueDeserializer.deserialize(var1, var2);
    }

    public final void set(Object var1, String var2, Object var3) {
        try {
            this._setter.invoke(var1, var2, var3);
        } catch (Exception var5) {
            this._throwAsIOE(var5, var2, var3);
        }
    }

    protected void _throwAsIOE(Exception var1, String var2, Object var3) {
        if (var1 instanceof IllegalArgumentException) {
            String var7 = var3 == null ? "[NULL]" : var3.getClass().getName();
            StringBuilder var5 = new StringBuilder("Problem deserializing \"any\" property '").append(var2);
            var5.append("' of class " + this.getClassName() + " (expected type: ").append(this._type);
            var5.append("; actual type: ").append(var7).append(")");
            String var6 = var1.getMessage();
            if (var6 != null) {
                var5.append(", problem: ").append(var6);
            } else {
                var5.append(" (no error message provided)");
            }

            throw new JsonMappingException(var5.toString(), null, var1);
        } else {
            if (var1 instanceof IOException) {
                throw (IOException)var1;
            }

            if (var1 instanceof RuntimeException) {
                throw (RuntimeException)var1;
            }

            Throwable var4 = var1;

            while (var4.getCause() != null) {
                var4 = var4.getCause();
            }

            throw new JsonMappingException(var4.getMessage(), null, var4);
        }
    }

    private String getClassName() {
        return this._setter.getDeclaringClass().getName();
    }

    @Override
    public String toString() {
        return "[any property on class " + this.getClassName() + "]";
    }
}

