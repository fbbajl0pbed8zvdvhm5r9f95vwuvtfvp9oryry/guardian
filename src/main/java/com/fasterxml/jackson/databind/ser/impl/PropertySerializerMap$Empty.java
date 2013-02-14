package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertySerializerMap$Empty extends PropertySerializerMap {
    protected static final PropertySerializerMap$Empty instance = new PropertySerializerMap$Empty();

    private PropertySerializerMap$Empty() {
    }

    @Override
    public JsonSerializer<Object> serializerFor(Class<?> var1) {
        return null;
    }

    @Override
    public PropertySerializerMap newWith(Class<?> var1, JsonSerializer<Object> var2) {
        return new PropertySerializerMap$Single(var1, var2);
    }
}

