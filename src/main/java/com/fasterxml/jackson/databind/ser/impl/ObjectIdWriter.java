package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdWriter {
    public final JavaType idType;
    public final SerializedString propertyName;
    public final ObjectIdGenerator<?> generator;
    public final JsonSerializer<Object> serializer;

    protected ObjectIdWriter(JavaType var1, SerializedString var2, ObjectIdGenerator<?> var3, JsonSerializer<?> var4) {
        this.idType = var1;
        this.propertyName = var2;
        this.generator = var3;
        this.serializer = var4;
    }

    public static ObjectIdWriter construct(JavaType var0, String var1, ObjectIdGenerator<?> var2) {
        SerializedString var3 = var1 == null ? null : new SerializedString(var1);
        return new ObjectIdWriter(var0, var3, var2, null);
    }

    public ObjectIdWriter withSerializer(JsonSerializer<?> var1) {
        return new ObjectIdWriter(this.idType, this.propertyName, this.generator, var1);
    }
}

