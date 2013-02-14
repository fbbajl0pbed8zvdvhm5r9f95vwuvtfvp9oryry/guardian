package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertySerializerMap$TypeAndSerializer {
    public final Class<?> type;
    public final JsonSerializer<Object> serializer;

    public PropertySerializerMap$TypeAndSerializer(Class<?> var1, JsonSerializer<Object> var2) {
        this.type = var1;
        this.serializer = var2;
    }
}

