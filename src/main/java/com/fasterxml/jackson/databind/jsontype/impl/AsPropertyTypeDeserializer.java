package com.fasterxml.jackson.databind.jsontype.impl;

import com.fasterxml.jackson.annotation.JsonTypeInfo$As;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.core.util.JsonParserSequence;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeIdResolver;
import com.fasterxml.jackson.databind.util.TokenBuffer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AsPropertyTypeDeserializer extends AsArrayTypeDeserializer {
    public AsPropertyTypeDeserializer(JavaType var1, TypeIdResolver var2, String var3, boolean var4, Class<?> var5) {
        super(var1, var2, var3, var4, var5);
    }

    public AsPropertyTypeDeserializer(AsPropertyTypeDeserializer var1, BeanProperty var2) {
        super(var1, var2);
    }

    @Override
    public TypeDeserializer forProperty(BeanProperty var1) {
        return var1 == this._property ? this : new AsPropertyTypeDeserializer(this, var1);
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.PROPERTY;
    }

    @Override
    public Object deserializeTypedFromObject(JsonParser var1, DeserializationContext var2) {
        JsonToken var3 = var1.getCurrentToken();
        if (var3 == JsonToken.START_OBJECT) {
            var3 = var1.nextToken();
        } else {
            if (var3 == JsonToken.START_ARRAY) {
                return this._deserializeTypedUsingDefaultImpl(var1, var2, null);
            }

            if (var3 != JsonToken.FIELD_NAME) {
                return this._deserializeTypedUsingDefaultImpl(var1, var2, null);
            }
        }

        TokenBuffer var4 = null;

        while (var3 == JsonToken.FIELD_NAME) {
            String var5 = var1.getCurrentName();
            var1.nextToken();
            if (this._typePropertyName.equals(var5)) {
                return this._deserializeTypedForId(var1, var2, var4);
            }

            if (var4 == null) {
                var4 = new TokenBuffer(null);
            }

            var4.writeFieldName(var5);
            var4.copyCurrentStructure(var1);
            var3 = var1.nextToken();
        }

        return this._deserializeTypedUsingDefaultImpl(var1, var2, var4);
    }

    protected final Object _deserializeTypedForId(JsonParser var1, DeserializationContext var2, TokenBuffer var3) {
        String var4 = var1.getText();
        JsonDeserializer var5 = this._findDeserializer(var2, var4);
        if (this._typeIdVisible) {
            if (var3 == null) {
                var3 = new TokenBuffer(null);
            }

            var3.writeFieldName(var1.getCurrentName());
            var3.writeString(var4);
        }

        if (var3 != null) {
            var1 = JsonParserSequence.createFlattened(var3.asParser(var1), var1);
        }

        var1.nextToken();
        return var5.deserialize(var1, var2);
    }

    protected Object _deserializeTypedUsingDefaultImpl(JsonParser var1, DeserializationContext var2, TokenBuffer var3) {
        if (this._defaultImpl != null) {
            JsonDeserializer var5 = this._findDefaultImplDeserializer(var2);
            if (var3 != null) {
                var3.writeEndObject();
                var1 = var3.asParser(var1);
                var1.nextToken();
            }

            return var5.deserialize(var1, var2);
        } else {
            Object var4 = this._deserializeIfNatural(var1, var2);
            if (var4 != null) {
                return var4;
            } else if (var1.getCurrentToken() == JsonToken.START_ARRAY) {
                return super.deserializeTypedFromAny(var1, var2);
            } else {
                throw var2.wrongTokenException(
                    var1,
                    JsonToken.FIELD_NAME,
                    "missing property '" + this._typePropertyName + "' that is to contain type id  (for class " + this.baseTypeName() + ")"
                );
            }
        }
    }

    @Override
    public Object deserializeTypedFromAny(JsonParser var1, DeserializationContext var2) {
        return var1.getCurrentToken() == JsonToken.START_ARRAY ? super.deserializeTypedFromArray(var1, var2) : this.deserializeTypedFromObject(var1, var2);
    }

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    protected Object _deserializeIfNatural(JsonParser var1, DeserializationContext var2) {
        switch (var1.getCurrentToken()) {
            case VALUE_STRING:
                if (this._baseType.getRawClass().isAssignableFrom(String.class)) {
                    return var1.getText();
                }
                break;
            case VALUE_NUMBER_INT:
                if (this._baseType.getRawClass().isAssignableFrom(Integer.class)) {
                    return var1.getIntValue();
                }
                break;
            case VALUE_NUMBER_FLOAT:
                if (this._baseType.getRawClass().isAssignableFrom(Double.class)) {
                    return var1.getDoubleValue();
                }
                break;
            case VALUE_TRUE:
                if (this._baseType.getRawClass().isAssignableFrom(Boolean.class)) {
                    return Boolean.TRUE;
                }
                break;
            case VALUE_FALSE:
                if (this._baseType.getRawClass().isAssignableFrom(Boolean.class)) {
                    return Boolean.FALSE;
                }
        }

        return null;
    }
}

