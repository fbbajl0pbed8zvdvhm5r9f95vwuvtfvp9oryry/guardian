package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class StdArraySerializers$TypedPrimitiveArraySerializer<T> extends ArraySerializerBase<T> {
    protected final TypeSerializer _valueTypeSerializer;

    protected StdArraySerializers$TypedPrimitiveArraySerializer(Class<T> var1) {
        super(var1);
        this._valueTypeSerializer = null;
    }

    protected StdArraySerializers$TypedPrimitiveArraySerializer(
        StdArraySerializers$TypedPrimitiveArraySerializer<T> var1, BeanProperty var2, TypeSerializer var3
    ) {
        super(var1, var2);
        this._valueTypeSerializer = var3;
    }
}

