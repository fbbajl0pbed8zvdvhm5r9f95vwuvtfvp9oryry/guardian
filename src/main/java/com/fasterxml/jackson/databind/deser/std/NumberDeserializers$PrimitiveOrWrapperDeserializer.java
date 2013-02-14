package com.fasterxml.jackson.databind.deser.std;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class NumberDeserializers$PrimitiveOrWrapperDeserializer<T> extends StdScalarDeserializer<T> {
    final T _nullValue;

    protected NumberDeserializers$PrimitiveOrWrapperDeserializer(Class<T> var1, T var2) {
        super(var1);
        this._nullValue = (T)var2;
    }

    @Override
    public final T getNullValue() {
        return this._nullValue;
    }
}

