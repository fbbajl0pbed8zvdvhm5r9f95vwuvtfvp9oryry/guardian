package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class PropertySerializerMap {
    public abstract JsonSerializer<Object> serializerFor(Class<?> class_);

    public final PropertySerializerMap$SerializerAndMapResult findAndAddSerializer(Class<?> var1, SerializerProvider var2, BeanProperty var3) {
        JsonSerializer var4 = var2.findValueSerializer(var1, var3);
        return new PropertySerializerMap$SerializerAndMapResult(var4, this.newWith(var1, var4));
    }

    public final PropertySerializerMap$SerializerAndMapResult findAndAddSerializer(JavaType var1, SerializerProvider var2, BeanProperty var3) {
        JsonSerializer var4 = var2.findValueSerializer(var1, var3);
        return new PropertySerializerMap$SerializerAndMapResult(var4, this.newWith(var1.getRawClass(), var4));
    }

    public abstract PropertySerializerMap newWith(Class<?> class_, JsonSerializer<Object> jsonSerializer);

    public static PropertySerializerMap emptyMap() {
        return PropertySerializerMap$Empty.instance;
    }
}

