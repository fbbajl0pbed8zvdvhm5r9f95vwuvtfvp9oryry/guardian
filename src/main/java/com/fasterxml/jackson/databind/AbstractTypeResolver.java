package com.fasterxml.jackson.databind;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class AbstractTypeResolver {
    public JavaType findTypeMapping(DeserializationConfig var1, JavaType var2) {
        return null;
    }

    public JavaType resolveAbstractType(DeserializationConfig var1, JavaType var2) {
        return null;
    }
}

