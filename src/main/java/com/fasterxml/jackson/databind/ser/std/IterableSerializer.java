package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.annotation.JacksonStdImpl;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.ContainerSerializer;
import java.util.Iterator;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@JacksonStdImpl
@Environment(EnvType.CLIENT)
public class IterableSerializer extends AsArraySerializerBase<Iterable<?>> {
    public IterableSerializer(JavaType var1, boolean var2, TypeSerializer var3, BeanProperty var4) {
        super(Iterable.class, var1, var2, var3, var4, null);
    }

    public IterableSerializer(IterableSerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2, var3, var4);
    }

    @Override
    public ContainerSerializer<?> _withValueTypeSerializer(TypeSerializer var1) {
        return new IterableSerializer(this._elementType, this._staticTyping, var1, this._property);
    }

    public IterableSerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return new IterableSerializer(this, var1, var2, var3);
    }

    public boolean isEmpty(Iterable<?> var1) {
        return var1 == null || !var1.iterator().hasNext();
    }

    public boolean hasSingleElement(Iterable<?> var1) {
        return false;
    }

    public void serializeContents(Iterable<?> var1, JsonGenerator var2, SerializerProvider var3) {
        Iterator var4 = var1.iterator();
        if (var4.hasNext()) {
            TypeSerializer var5 = this._valueTypeSerializer;
            JsonSerializer var6 = null;
            Class var7 = null;

            do {
                Object var8 = var4.next();
                if (var8 == null) {
                    var3.defaultSerializeNull(var2);
                } else {
                    Class var9 = var8.getClass();
                    JsonSerializer var10;
                    if (var9 == var7) {
                        var10 = var6;
                    } else {
                        var10 = var3.findValueSerializer(var9, this._property);
                        var6 = var10;
                        var7 = var9;
                    }

                    if (var5 == null) {
                        var10.serialize(var8, var2, var3);
                    } else {
                        var10.serializeWithType(var8, var2, var3, var5);
                    }
                }
            } while (var4.hasNext());
        }
    }
}

