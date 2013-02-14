package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.KeyDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class StdKeyDeserializer$DelegatingKD extends KeyDeserializer {
    protected final Class<?> _keyClass;
    protected final JsonDeserializer<?> _delegate;

    protected StdKeyDeserializer$DelegatingKD(Class<?> var1, JsonDeserializer<?> var2) {
        this._keyClass = var1;
        this._delegate = var2;
    }

    @Override
    public final Object deserializeKey(String var1, DeserializationContext var2) {
        if (var1 == null) {
            return null;
        }

        try {
            Object var3 = this._delegate.deserialize(var2.getParser(), var2);
            if (var3 != null) {
                return var3;
            }
        } catch (Exception var4) {
            throw var2.weirdKeyException(this._keyClass, var1, "not a valid representation: " + var4.getMessage());
        }

        throw var2.weirdKeyException(this._keyClass, var1, "not a valid representation");
    }

    public Class<?> getKeyClass() {
        return this._keyClass;
    }
}

