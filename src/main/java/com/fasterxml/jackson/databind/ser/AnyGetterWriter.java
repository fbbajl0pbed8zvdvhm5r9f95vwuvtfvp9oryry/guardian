package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.BeanProperty;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.introspect.AnnotatedMember;
import com.fasterxml.jackson.databind.ser.std.MapSerializer;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class AnyGetterWriter {
    protected final BeanProperty _property;
    protected final AnnotatedMember _accessor;
    protected MapSerializer _serializer;

    public AnyGetterWriter(BeanProperty var1, AnnotatedMember var2, MapSerializer var3) {
        this._accessor = var2;
        this._property = var1;
        this._serializer = var3;
    }

    public void getAndSerialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Object var4 = this._accessor.getValue(var1);
        if (var4 != null) {
            if (!(var4 instanceof Map)) {
                throw new JsonMappingException(
                    "Value returned by 'any-getter' (" + this._accessor.getName() + "()) not java.util.Map but " + var4.getClass().getName()
                );
            }

            this._serializer.serializeFields((Map<?, ?>)var4, var2, var3);
        }
    }

    public void resolve(SerializerProvider var1) {
        this._serializer = (MapSerializer)this._serializer.createContextual(var1, this._property);
    }
}

