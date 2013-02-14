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
public class AsArrayTypeDeserializer extends TypeDeserializerBase {
    public AsArrayTypeDeserializer(JavaType var1, TypeIdResolver var2, String var3, boolean var4, Class<?> var5) {
        super(var1, var2, var3, var4, var5);
    }

    public AsArrayTypeDeserializer(AsArrayTypeDeserializer var1, BeanProperty var2) {
        super(var1, var2);
    }

    @Override
    public TypeDeserializer forProperty(BeanProperty var1) {
        return var1 == this._property ? this : new AsArrayTypeDeserializer(this, var1);
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.WRAPPER_ARRAY;
    }

    @Override
    public Object deserializeTypedFromArray(JsonParser var1, DeserializationContext var2) {
        return this._deserialize(var1, var2);
    }

    @Override
    public Object deserializeTypedFromObject(JsonParser var1, DeserializationContext var2) {
        return this._deserialize(var1, var2);
    }

    @Override
    public Object deserializeTypedFromScalar(JsonParser var1, DeserializationContext var2) {
        return this._deserialize(var1, var2);
    }

    @Override
    public Object deserializeTypedFromAny(JsonParser var1, DeserializationContext var2) {
        return this._deserialize(var1, var2);
    }

    private final Object _deserialize(JsonParser var1, DeserializationContext var2) {
        boolean var3 = var1.isExpectedStartArrayToken();
        String var4 = this._locateTypeId(var1, var2);
        JsonDeserializer var5 = this._findDeserializer(var2, var4);
        if (this._typeIdVisible && var1.getCurrentToken() == JsonToken.START_OBJECT) {
            TokenBuffer var6 = new TokenBuffer(null);
            var6.writeStartObject();
            var6.writeFieldName(this._typePropertyName);
            var6.writeString(var4);
            var1 = JsonParserSequence.createFlattened(var6.asParser(var1), var1);
            var1.nextToken();
        }

        Object var7 = var5.deserialize(var1, var2);
        if (var3 && var1.nextToken() != JsonToken.END_ARRAY) {
            throw var2.wrongTokenException(var1, JsonToken.END_ARRAY, "expected closing END_ARRAY after type information and deserialized value");
        } else {
            return var7;
        }
    }

    protected final String _locateTypeId(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            if (this._defaultImpl != null) {
                return this._idResolver.idFromBaseType();
            } else {
                throw var2.wrongTokenException(
                    var1, JsonToken.START_ARRAY, "need JSON Array to contain As.WRAPPER_ARRAY type information for class " + this.baseTypeName()
                );
            }
        } else if (var1.nextToken() != JsonToken.VALUE_STRING) {
            if (this._defaultImpl != null) {
                return this._idResolver.idFromBaseType();
            } else {
                throw var2.wrongTokenException(
                    var1, JsonToken.VALUE_STRING, "need JSON String that contains type id (for subtype of " + this.baseTypeName() + ")"
                );
            }
        } else {
            String var3 = var1.getText();
            var1.nextToken();
            return var3;
        }
    }
}

