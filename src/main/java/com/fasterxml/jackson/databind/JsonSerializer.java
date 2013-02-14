package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonSerializer<T> {
    public JsonSerializer<T> unwrappingSerializer(NameTransformer var1) {
        return this;
    }

    public boolean isUnwrappingSerializer() {
        return false;
    }

    public abstract void serialize(T object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);

    public void serializeWithType(T var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        Class var5 = this.handledType();
        if (var5 == null) {
            var5 = var1.getClass();
        }

        throw new UnsupportedOperationException("Type id handling not implemented for type " + var5.getName());
    }

    public Class<T> handledType() {
        return null;
    }

    public boolean isEmpty(T var1) {
        return var1 == null;
    }

    public boolean usesObjectId() {
        return false;
    }
}

