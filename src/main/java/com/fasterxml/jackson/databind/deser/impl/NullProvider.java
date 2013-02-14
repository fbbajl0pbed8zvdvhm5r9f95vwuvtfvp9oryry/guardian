package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class NullProvider {
    private final Object _nullValue;
    private final boolean _isPrimitive;
    private final Class<?> _rawType;

    public NullProvider(JavaType var1, Object var2) {
        this._nullValue = var2;
        this._isPrimitive = var1.isPrimitive();
        this._rawType = var1.getRawClass();
    }

    public Object nullValue(DeserializationContext var1) {
        if (this._isPrimitive && var1.isEnabled(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)) {
            throw var1.mappingException(
                "Can not map JSON null into type "
                    + this._rawType.getName()
                    + " (set DeserializationConfig.DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES to 'false' to allow)"
            );
        } else {
            return this._nullValue;
        }
    }
}

