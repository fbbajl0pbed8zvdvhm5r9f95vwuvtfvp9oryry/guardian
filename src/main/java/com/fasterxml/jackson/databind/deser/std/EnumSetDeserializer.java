package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.ContextualDeserializer;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import java.util.EnumSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumSetDeserializer extends StdDeserializer<EnumSet<?>> implements ContextualDeserializer {
    protected final JavaType _enumType;
    protected final Class<Enum> _enumClass;
    protected JsonDeserializer<Enum<?>> _enumDeserializer;

    public EnumSetDeserializer(JavaType var1, JsonDeserializer<?> var2) {
        super(EnumSet.class);
        this._enumType = var1;
        this._enumClass = (Class<Enum>)var1.getRawClass();
        this._enumDeserializer = var2;
    }

    public EnumSetDeserializer withDeserializer(JsonDeserializer<?> var1) {
        return this._enumDeserializer == var1 ? this : new EnumSetDeserializer(this._enumType, var1);
    }

    @Override
    public boolean isCachable() {
        return true;
    }

    @Override
    public JsonDeserializer<?> createContextual(DeserializationContext var1, BeanProperty var2) {
        JsonDeserializer var3 = this._enumDeserializer;
        if (var3 == null) {
            var3 = var1.findContextualValueDeserializer(this._enumType, var2);
        } else if (var3 instanceof ContextualDeserializer) {
            var3 = ((ContextualDeserializer)var3).createContextual(var1, var2);
        }

        return this.withDeserializer(var3);
    }

    public EnumSet<?> deserialize(JsonParser var1, DeserializationContext var2) {
        if (!var1.isExpectedStartArrayToken()) {
            throw var2.mappingException(EnumSet.class);
        }

        EnumSet var3 = this.constructSet();

        JsonToken var4;
        while ((var4 = var1.nextToken()) != JsonToken.END_ARRAY) {
            if (var4 == JsonToken.VALUE_NULL) {
                throw var2.mappingException(this._enumClass);
            }

            Enum var5 = this._enumDeserializer.deserialize(var1, var2);
            if (var5 != null) {
                var3.add(var5);
            }
        }

        return var3;
    }

    @Override
    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromArray(var1, var2);
    }

    private EnumSet constructSet() {
        return EnumSet.noneOf(this._enumClass);
    }
}

