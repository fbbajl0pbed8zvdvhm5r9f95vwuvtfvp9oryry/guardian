package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.impl.IndexedListSerializer;
import com.fasterxml.jackson.databind.ser.impl.IteratorSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class StdContainerSerializers {
    protected StdContainerSerializers() {
    }

    public static ContainerSerializer<?> indexedListSerializer(JavaType var0, boolean var1, TypeSerializer var2, BeanProperty var3, JsonSerializer<Object> var4) {
        return new IndexedListSerializer(var0, var1, var2, null, var4);
    }

    public static ContainerSerializer<?> collectionSerializer(JavaType var0, boolean var1, TypeSerializer var2, BeanProperty var3, JsonSerializer<Object> var4) {
        return new CollectionSerializer(var0, var1, var2, null, var4);
    }

    public static ContainerSerializer<?> iteratorSerializer(JavaType var0, boolean var1, TypeSerializer var2) {
        return new IteratorSerializer(var0, var1, var2, null);
    }

    public static ContainerSerializer<?> iterableSerializer(JavaType var0, boolean var1, TypeSerializer var2) {
        return new IterableSerializer(var0, var1, var2, null);
    }

    public static JsonSerializer<?> enumSetSerializer(JavaType var0) {
        return new EnumSetSerializer(var0, null);
    }
}

