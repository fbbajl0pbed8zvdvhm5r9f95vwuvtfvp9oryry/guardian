package com.fasterxml.jackson.databind.deser.std;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class NumberDeserializers$PrimitiveOrWrapperDeserializer extends StdScalarDeserializer {
    final Object _nullValue;

    protected NumberDeserializers$PrimitiveOrWrapperDeserializer(Class var1, Object var2) {
        super(var1);
        this._nullValue = var2;
    }

    @Override
    public final Object getNullValue() {
        return this._nullValue;
    }
}

