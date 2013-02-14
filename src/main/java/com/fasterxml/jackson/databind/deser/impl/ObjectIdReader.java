package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.annotation.ObjectIdGenerator;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class ObjectIdReader {
    public final JavaType idType;
    public final String propertyName;
    public final ObjectIdGenerator<?> generator;
    public final JsonDeserializer<Object> deserializer;
    public final SettableBeanProperty idProperty;

    protected ObjectIdReader(JavaType var1, String var2, ObjectIdGenerator<?> var3, JsonDeserializer<?> var4, SettableBeanProperty var5) {
        this.idType = var1;
        this.propertyName = var2;
        this.generator = var3;
        this.deserializer = var4;
        this.idProperty = var5;
    }

    public static ObjectIdReader construct(JavaType var0, String var1, ObjectIdGenerator<?> var2, JsonDeserializer<?> var3, SettableBeanProperty var4) {
        return new ObjectIdReader(var0, var1, var2, var3, var4);
    }
}

