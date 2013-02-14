package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import com.fasterxml.jackson.databind.ser.std.AsArraySerializerBase;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class IteratorSerializer extends AsArraySerializerBase<Iterator<?>> {
    public IteratorSerializer(JavaType var1, boolean var2, TypeSerializer var3, BeanProperty var4) {
        super(Iterator.class, var1, var2, var3, var4, null);
    }

    public IteratorSerializer(IteratorSerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2, var3, var4);
    }

    public boolean isEmpty(Iterator<?> var1) {
        return var1 == null || !var1.hasNext();
    }

    public boolean hasSingleElement(Iterator<?> var1) {
        return false;
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new IteratorSerializer(this._elementType, this._staticTyping, var1, this._property);
    }

    public IteratorSerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return new IteratorSerializer(this, var1, var2, var3);
    }

    public void serializeContents(Iterator<?> var1, JsonGenerator var2, SerializerProvider var3) {
        if (var1.hasNext()) {
            TypeSerializer var4 = this._valueTypeSerializer;
            JsonSerializer var5 = null;
            Class var6 = null;

            do {
                Object var7 = var1.next();
                if (var7 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    Class var8 = var7.getClass();
                    JsonSerializer var9;
                    if (var8 == var6) {
                        var9 = var5;
                    } else {
                        var9 = var3.findValueSerializer(var8, this._property);
                        var5 = var9;
                        var6 = var8;
                    }

                    if (var4 == null) {
                        var9.serialize(var7, var2, var3);
                    } else {
                        var9.serializeWithType(var7, var2, var3, var4);
                    }
                }
            } while (var1.hasNext());
        }
    }
}

