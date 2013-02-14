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
public class AsWrapperTypeDeserializer extends TypeDeserializerBase {
    public AsWrapperTypeDeserializer(JavaType var1, TypeIdResolver var2, String var3, boolean var4, Class<?> var5) {
        super(var1, var2, var3, var4, null);
    }

    protected AsWrapperTypeDeserializer(AsWrapperTypeDeserializer var1, BeanProperty var2) {
        super(var1, var2);
    }

    @Override
    public TypeDeserializer forProperty(BeanProperty var1) {
        return var1 == this._property ? this : new AsWrapperTypeDeserializer(this, var1);
    }

    @Override
    public JsonTypeInfo$As getTypeInclusion() {
        return JsonTypeInfo$As.WRAPPER_OBJECT;
    }

    @Override
    public Object deserializeTypedFromObject(JsonParser var1, DeserializationContext var2) {
        return this._deserialize(var1, var2);
    }

    @Override
    public Object deserializeTypedFromArray(JsonParser var1, DeserializationContext var2) {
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
        if (var1.getCurrentToken() != JsonToken.START_OBJECT) {
            throw var2.wrongTokenException(
                var1, JsonToken.START_OBJECT, "need JSON Object to contain As.WRAPPER_OBJECT type information for class " + this.baseTypeName()
            );
        }

        if (var1.nextToken() != JsonToken.FIELD_NAME) {
            throw var2.wrongTokenException(var1, JsonToken.FIELD_NAME, "need JSON String that contains type id (for subtype of " + this.baseTypeName() + ")");
        }

        String var3 = var1.getText();
        JsonDeserializer var4 = this._findDeserializer(var2, var3);
        var1.nextToken();
        if (this._typeIdVisible && var1.getCurrentToken() == JsonToken.START_OBJECT) {
            TokenBuffer var5 = new TokenBuffer(null);
            var5.writeStartObject();
            var5.writeFieldName(this._typePropertyName);
            var5.writeString(var3);
            var1 = JsonParserSequence.createFlattened(var5.asParser(var1), var1);
            var1.nextToken();
        }

        Object var6 = var4.deserialize(var1, var2);
        if (var1.nextToken() != JsonToken.END_OBJECT) {
            throw var2.wrongTokenException(var1, JsonToken.END_OBJECT, "expected closing END_OBJECT after type information and deserialized value");
        } else {
            return var6;
        }
    }
}

