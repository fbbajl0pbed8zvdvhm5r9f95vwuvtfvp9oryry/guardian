package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.type.ArrayType;
import com.fasterxml.jackson.databind.util.ObjectBuffer;
import java.lang.reflect.Array;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class ObjectArrayDeserializer extends ContainerDeserializerBase<Object[]> implements ContextualDeserializer {
    protected final ArrayType _arrayType;
    protected final boolean _untyped;
    protected final Class<?> _elementClass;
    protected JsonDeserializer<Object> _elementDeserializer;
    protected final TypeDeserializer _elementTypeDeserializer;

    public ObjectArrayDeserializer(ArrayType var1, JsonDeserializer<Object> var2, TypeDeserializer var3) {
        super(Object[].class);
        this._arrayType = var1;
        this._elementClass = var1.getContentType().getRawClass();
        this._untyped = this._elementClass == Object.class;
        this._elementDeserializer = var2;
        this._elementTypeDeserializer = var3;
    }

    public ObjectArrayDeserializer withDeserializer(TypeDeserializer var1, JsonDeserializer<?> var2) {
        return var2 == this._elementDeserializer && var1 == this._elementTypeDeserializer ? this : new ObjectArrayDeserializer(this._arrayType, var2, var1);
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = this._elementDeserializer;
        if (var3 == null) {
            var3 = var1.findContextualValueDeserializer(this._arrayType.getContentType(), var2);
        } else if (var3 instanceof ContextualDeserializer) {
            var3 = ((ContextualDeserializer)var3).createContextual(var1, var2);
        }

        TypeDeserializer var4 = this._elementTypeDeserializer;
        if (var4 != null) {
            var4 = var4.forProperty(var2);
        }

        return this.withDeserializer(var4, var3);
    }

    @Override
    public JavaType getContentType() {
        return this._arrayType.getContentType();
    }

    @Override
    public JsonDeserializer<Object> getContentDeserializer() {
        return this._elementDeserializer;
    }

    public Object[] deserialize(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            return this.handleNonArray(var1, var2);
        }

        ObjectBuffer var3 = var2.leaseObjectBuffer();
        Object[] var4 = var3.resetAndStart();
        int var5 = 0;
        TypeDeserializer var7 = this._elementTypeDeserializer;

        JsonToken var6;
        while ((var6 = var1.nextToken()) != JsonToken.END_ARRAY) {
            Object var8;
            if (var6 == JsonToken.VALUE_NULL) {
                var8 = null;
            } else if (var7 == null) {
                var8 = this._elementDeserializer.deserialize(var1, var2);
            } else {
                var8 = this._elementDeserializer.deserializeWithType(var1, var2, var7);
            }

            if (var5 >= var4.length) {
                var4 = var3.appendCompletedChunk(var4);
                var5 = 0;
            }

            var4[var5++] = var8;
        }

        Object[] var9;
        if (this._untyped) {
            var9 = var3.completeAndClearBuffer(var4, var5);
        } else {
            var9 = var3.completeAndClearBuffer(var4, var5, (Class<Object>)this._elementClass);
        }

        var2.returnObjectBuffer(var3);
        return var9;
    }

    public Object[] deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return (Object[])var3.deserializeTypedFromArray(var1, var2);
    }

    protected Byte[] deserializeFromBase64(JsonParser var1, DeserializationContext var2) {
        byte[] var3 = var1.getBinaryValue(var2.getBase64Variant());
        Byte[] var4 = new Byte[var3.length];
        int var5 = 0;

        for (int var6 = var3.length; var5 < var6; var5++) {
            var4[var5] = var3[var5];
        }

        return var4;
    }

    private final Object[] handleNonArray(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.VALUE_STRING && var2.isEnabled(DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT)) {
            String var3 = var1.getText();
            if (var3.length() == 0) {
                return null;
            }
        }

        if (!var2.isEnabled(DeserializationFeature.ACCEPT_SINGLE_VALUE_AS_ARRAY)) {
            if (var1.getCurrentToken() == JsonToken.VALUE_STRING && this._elementClass == Byte.class) {
                return this.deserializeFromBase64(var1, var2);
            } else {
                throw var2.mappingException(this._arrayType.getRawClass());
            }
        } else {
            JsonToken var6 = var1.getCurrentToken();
            Object var4;
            if (var6 == JsonToken.VALUE_NULL) {
                var4 = null;
            } else if (this._elementTypeDeserializer == null) {
                var4 = this._elementDeserializer.deserialize(var1, var2);
            } else {
                var4 = this._elementDeserializer.deserializeWithType(var1, var2, this._elementTypeDeserializer);
            }

            Object[] var5;
            if (this._untyped) {
                var5 = new Object[1];
            } else {
                var5 = (Object[])Array.newInstance(this._elementClass, 1);
            }

            var5[0] = var4;
            return var5;
        }
    }
}

