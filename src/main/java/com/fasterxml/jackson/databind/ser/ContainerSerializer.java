package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.std.StdSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ContainerSerializer<T> extends StdSerializer<T> {
    public ContainerSerializer(Class<T> var1) {
        super(var1);
    }

    public ContainerSerializer(Class<?> var1, boolean var2) {
        super(var1, var2);
    }

    public ContainerSerializer(ContainerSerializer<?> var1) {
        super(var1._handledType, false);
    }

    public ContainerSerializer<?> withValueTypeSerializer(TypeSerializer var1) {
        return var1 == null ? this : this._withValueTypeSerializer(var1);
    }

    public abstract JavaType getContentType();

    public abstract JsonSerializer<?> getContentSerializer();

    @Override
    public abstract boolean isEmpty(T object);

    public abstract boolean hasSingleElement(T object);

    protected abstract ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer typeSerializer);
}

