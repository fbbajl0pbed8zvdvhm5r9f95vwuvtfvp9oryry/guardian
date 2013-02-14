package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class PropertySerializerMap$SerializerAndMapResult {
    public final JsonSerializer<Object> serializer;
    public final PropertySerializerMap map;

    public PropertySerializerMap$SerializerAndMapResult(JsonSerializer<Object> var1, PropertySerializerMap var2) {
        this.serializer = var1;
        this.map = var2;
    }
}

