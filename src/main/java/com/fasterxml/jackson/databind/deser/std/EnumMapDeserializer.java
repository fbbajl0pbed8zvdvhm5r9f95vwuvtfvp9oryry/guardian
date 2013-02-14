package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.EnumMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumMapDeserializer extends StdDeserializer<EnumMap<?, ?>> implements ContextualDeserializer {
    protected final JavaType _mapType;
    protected final Class<?> _enumClass;
    protected JsonDeserializer<Enum<?>> _keyDeserializer;
    protected JsonDeserializer<Object> _valueDeserializer;

    public EnumMapDeserializer(JavaType var1, JsonDeserializer<?> var2, JsonDeserializer<?> var3) {
        super(EnumMap.class);
        this._mapType = var1;
        this._enumClass = var1.getKeyType().getRawClass();
        this._keyDeserializer = var2;
        this._valueDeserializer = var3;
    }

    public EnumMapDeserializer withResolved(JsonDeserializer<?> var1, JsonDeserializer<?> var2) {
        return var1 == this._keyDeserializer && var2 == this._valueDeserializer ? this : new EnumMapDeserializer(this._mapType, var1, var2);
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = this._keyDeserializer;
        if (var3 == null) {
            var3 = var1.findContextualValueDeserializer(this._mapType.getKeyType(), var2);
        }

        JsonDeserializer var4 = this._valueDeserializer;
        if (var4 == null) {
            var4 = var1.findContextualValueDeserializer(this._mapType.getContentType(), var2);
        } else if (var4 instanceof ContextualDeserializer) {
            var4 = ((ContextualDeserializer)var4).createContextual(var1, var2);
        }

        return this.withResolved(var3, var4);
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    public EnumMap<?, ?> deserialize(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() != JsonToken.START_OBJECT) {
            throw var2.mappingException(EnumMap.class);
        }

        EnumMap var3 = this.constructMap();

        while (var1.nextToken() != JsonToken.END_OBJECT) {
            Enum var4 = this._keyDeserializer.deserialize(var1, var2);
            if (var4 == null) {
                if (!var2.isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)) {
                    throw var2.weirdStringException(this._enumClass, "value not one of declared Enum instance names");
                }

                var1.nextToken();
                var1.skipChildren();
            } else {
                JsonToken var5 = var1.nextToken();
                Object var6 = var5 == JsonToken.VALUE_NULL ? null : this._valueDeserializer.deserialize(var1, var2);
                var3.put(var4, var6);
            }
        }

        return var3;
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromObject(var1, var2);
    }

    private EnumMap<?, ?> constructMap() {
        return new EnumMap<>(this._enumClass);
    }
}

