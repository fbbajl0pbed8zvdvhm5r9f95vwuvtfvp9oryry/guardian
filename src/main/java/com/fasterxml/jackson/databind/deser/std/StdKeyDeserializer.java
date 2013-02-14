package com.fasterxml.jackson.databind.deser.std;

import com.fasterxml.jackson.core.io.NumberInput;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.KeyDeserializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class StdKeyDeserializer extends KeyDeserializer {
    protected final Class<?> _keyClass;

    protected StdKeyDeserializer(Class<?> var1) {
        this._keyClass = var1;
    }

    @Override
    public final Object deserializeKey(String var1, DeserializationContext var2) {
        if (var1 == null) {
            return null;
        }

        try {
            Object var3 = this._parse(var1, var2);
            if (var3 != null) {
                return var3;
            }
        } catch (Exception var4) {
            throw var2.weirdKeyException(this._keyClass, var1, "not a valid representation: " + var4.getMessage());
        }

        if (this._keyClass.isEnum() && var2.getConfig().isEnabled(DeserializationFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL)) {
            return null;
        } else {
            throw var2.weirdKeyException(this._keyClass, var1, "not a valid representation");
        }
    }

    public Class<?> getKeyClass() {
        return this._keyClass;
    }

    protected abstract Object _parse(String string, DeserializationContext deserializationContext);

    protected int _parseInt(String var1) {
        return Integer.parseInt(var1);
    }

    protected long _parseLong(String var1) {
        return Long.parseLong(var1);
    }

    protected double _parseDouble(String var1) {
        return NumberInput.parseDouble(var1);
    }
}

