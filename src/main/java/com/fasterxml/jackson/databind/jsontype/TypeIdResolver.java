package com.fasterxml.jackson.databind.jsontype;

import com.fasterxml.jackson.annotation.JsonTypeInfo$Id;
import com.fasterxml.jackson.databind.JavaType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface TypeIdResolver {
    void init(JavaType javaType);

    String idFromValue(Object object);

    String idFromValueAndType(Object object, Class<?> class_);

    String idFromBaseType();

    JavaType typeFromId(String string);

    JsonTypeInfo$Id getMechanism();
}

