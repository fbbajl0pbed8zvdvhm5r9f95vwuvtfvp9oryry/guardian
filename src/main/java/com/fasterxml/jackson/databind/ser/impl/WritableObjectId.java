package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class WritableObjectId {
    public final ObjectIdGenerator<?> generator;
    public JsonSerializer<Object> serializer;
    public Object id;

    public WritableObjectId(ObjectIdGenerator<?> var1) {
        this.generator = var1;
    }
}

