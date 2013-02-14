package com.fasterxml.jackson.databind.ser.std;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import java.util.EnumSet;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EnumSetSerializer extends AsArraySerializerBase<EnumSet<? extends Enum<?>>> {
    public EnumSetSerializer(JavaType var1, BeanProperty var2) {
        super(EnumSet.class, var1, true, null, var2, null);
    }

    public EnumSetSerializer(EnumSetSerializer var1, BeanProperty var2, TypeSerializer var3, JsonSerializer<?> var4) {
        super(var1, var2, var3, var4);
    }

    public EnumSetSerializer _withValueTypeSerializer(TypeSerializer var1) {
        return this;
    }

    public EnumSetSerializer withResolved(BeanProperty var1, TypeSerializer var2, JsonSerializer<?> var3) {
        return new EnumSetSerializer(this, var1, var2, var3);
    }

    public boolean isEmpty(EnumSet<? extends Enum<?>> var1) {
        return var1 == null || var1.isEmpty();
    }

    public boolean hasSingleElement(EnumSet<? extends Enum<?>> var1) {
        return var1.size() == 1;
    }

    public void serializeContents(EnumSet<? extends Enum<?>> var1, JsonGenerator var2, SerializerProvider var3) {
        JsonSerializer var4 = this._elementSerializer;

        for (Enum var6 : var1) {
            if (var4 == null) {
                var4 = var3.findValueSerializer(var6.getDeclaringClass(), this._property);
            }

            var4.serialize(var6, var2, var3);
        }
    }
}

