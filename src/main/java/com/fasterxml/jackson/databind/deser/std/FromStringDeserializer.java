package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonToken;
import com.fasterxml.jackson.databind.DeserializationContext;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class FromStringDeserializer<T> extends StdScalarDeserializer<T> {
    public FromStringDeserializer(Class<?> var1) {
        super(var1);
    }

    @Override
    public final T deserialize(JsonParser var1, DeserializationContext var2) {
        if (var1.getCurrentToken() == JsonToken.VALUE_STRING) {
            String var6 = var1.getText().trim();
            if (var6.length() == 0) {
                return null;
            }

            try {
                Object var4 = this._deserialize(var6, var2);
                if (var4 != null) {
                    return (T)var4;
                }
            } catch (IllegalArgumentException var5) {
            }

            throw var2.weirdStringException(this._valueClass, "not a valid textual representation");
        } else if (var1.getCurrentToken() == JsonToken.VALUE_EMBEDDED_OBJECT) {
            Object var3 = var1.getEmbeddedObject();
            if (var3 == null) {
                return null;
            } else {
                return (T)(this._valueClass.isAssignableFrom(var3.getClass()) ? var3 : this._deserializeEmbedded(var3, var2));
            }
        } else {
            throw var2.mappingException(this._valueClass);
        }
    }

    protected abstract T _deserialize(String string, DeserializationContext deserializationContext);

    protected T _deserializeEmbedded(Object var1, DeserializationContext var2) {
        throw var2.mappingException("Don't know how to convert embedded Object of type " + var1.getClass().getName() + " into " + this._valueClass.getName());
    }
}

