package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnwrappingBeanPropertyWriter extends BeanPropertyWriter {
    protected final NameTransformer _nameTransformer;

    public UnwrappingBeanPropertyWriter(BeanPropertyWriter var1, NameTransformer var2) {
        super(var1);
        this._nameTransformer = var2;
    }

    private UnwrappingBeanPropertyWriter(UnwrappingBeanPropertyWriter var1, NameTransformer var2, SerializedString var3) {
        super(var1, var3);
        this._nameTransformer = var2;
    }

    public UnwrappingBeanPropertyWriter rename(NameTransformer var1) {
        String var2 = this._name.getValue();
        String var3 = var1.transform(var2);
        var1 = NameTransformer.chainedTransformer(var1, this._nameTransformer);
        return new UnwrappingBeanPropertyWriter(this, var1, new SerializedString(var3));
    }

    @Override
    public void serializeAsField(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Object var4 = this.get(var1);
        if (var4 != null) {
            JsonSerializer var5 = this._serializer;
            if (var5 == null) {
                Class var6 = var4.getClass();
                PropertySerializerMap var7 = this._dynamicSerializers;
                var5 = var7.serializerFor(var6);
                if (var5 == null) {
                    var5 = this._findAndAddDynamic(var7, var6, var3);
                }
            }

            if (this._suppressableValue != null) {
                if (MARKER_FOR_EMPTY == this._suppressableValue) {
                    if (var5.isEmpty(var4)) {
                        return;
                    }
                } else if (this._suppressableValue.equals(var4)) {
                    return;
                }
            }

            if (var4 == var1) {
                this._handleSelfReference(var1, var5);
            }

            if (!var5.isUnwrappingSerializer()) {
                var2.writeFieldName(this._name);
            }

            if (this._typeSerializer == null) {
                var5.serialize(var4, var2, var3);
            } else {
                var5.serializeWithType(var4, var2, var3, this._typeSerializer);
            }
        }
    }

    @Override
    public void assignSerializer(JsonSerializer<Object> var1) {
        super.assignSerializer(var1);
        if (this._serializer != null) {
            NameTransformer var2 = this._nameTransformer;
            if (this._serializer.isUnwrappingSerializer()) {
                var2 = NameTransformer.chainedTransformer(var2, ((UnwrappingBeanSerializer)this._serializer)._nameTransformer);
            }

            this._serializer = this._serializer.unwrappingSerializer(var2);
        }
    }

    @Override
    protected JsonSerializer<Object> _findAndAddDynamic(PropertySerializerMap var1, Class<?> var2, SerializerProvider var3) {
        JsonSerializer var4;
        if (this._nonTrivialBaseType != null) {
            JavaType var5 = var3.constructSpecializedType(this._nonTrivialBaseType, var2);
            var4 = var3.findValueSerializer(var5, this);
        } else {
            var4 = var3.findValueSerializer(var2, this);
        }

        NameTransformer var7 = this._nameTransformer;
        if (var4.isUnwrappingSerializer()) {
            var7 = NameTransformer.chainedTransformer(var7, ((UnwrappingBeanSerializer)var4)._nameTransformer);
        }

        var4 = var4.unwrappingSerializer(var7);
        this._dynamicSerializers = this._dynamicSerializers.newWith(var2, var4);
        return var4;
    }
}

