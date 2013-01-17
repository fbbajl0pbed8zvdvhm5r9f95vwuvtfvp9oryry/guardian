package com.fasterxml.jackson.databind;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.deser.impl.ObjectIdReader;
import com.fasterxml.jackson.databind.jsontype.TypeDeserializer;
import com.fasterxml.jackson.databind.util.NameTransformer;
import java.util.Collection;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class JsonDeserializer {
    public abstract Object deserialize(JsonParser jsonParser, DeserializationContext deserializationContext);

    public Object deserialize(JsonParser var1, DeserializationContext var2, Object var3) {
        throw new UnsupportedOperationException("Can not update object of type " + var3.getClass().getName());
    }

    public Object deserializeWithType(JsonParser var1, DeserializationContext var2, TypeDeserializer var3) {
        return var3.deserializeTypedFromAny(var1, var2);
    }

    public JsonDeserializer unwrappingDeserializer(NameTransformer var1) {
        return this;
    }

    public Object getNullValue() {
        return null;
    }

    public Object getEmptyValue() {
        return this.getNullValue();
    }

    public Collection getKnownPropertyNames() {
        return null;
    }

    public boolean isCachable() {
        return false;
    }

    public ObjectIdReader getObjectIdReader() {
        return null;
    }
}

