package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class ArraySerializerBase<T> extends ContainerSerializer<T> {
    protected final BeanProperty _property;

    protected ArraySerializerBase(Class<T> var1) {
        super(var1);
        this._property = null;
    }

    public ArraySerializerBase(Class<T> var1, BeanProperty var2) {
        super(var1);
        this._property = var2;
    }

    protected ArraySerializerBase(ArraySerializerBase<?> var1) {
        super(var1._handledType, false);
        this._property = var1._property;
    }

    public ArraySerializerBase(ArraySerializerBase<?> var1, BeanProperty var2) {
        super(var1._handledType, false);
        this._property = var2;
    }

    @Override
    public final void serialize(T var1, JsonGenerator var2, SerializerProvider var3) {
        if (var3.isEnabled(SerializationFeature.WRITE_SINGLE_ELEM_ARRAYS_UNWRAPPED) && this.hasSingleElement((T)var1)) {
            this.serializeContents((T)var1, var2, var3);
        } else {
            var2.writeStartArray();
            this.serializeContents((T)var1, var2, var3);
            var2.writeEndArray();
        }
    }

    @Override
    public final void serializeWithType(T var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        var4.writeTypePrefixForArray(var1, var2);
        this.serializeContents((T)var1, var2, var3);
        var4.writeTypeSuffixForArray(var1, var2);
    }

    protected abstract void serializeContents(T object, JsonGenerator jsonGenerator, SerializerProvider serializerProvider);
}

