package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.std.BeanSerializerBase;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class UnwrappingBeanSerializer extends BeanSerializerBase {
    protected final NameTransformer _nameTransformer;

    public UnwrappingBeanSerializer(BeanSerializerBase var1, NameTransformer var2) {
        super(var1, var2);
        this._nameTransformer = var2;
    }

    public UnwrappingBeanSerializer(UnwrappingBeanSerializer var1, ObjectIdWriter var2) {
        super(var1, var2);
        this._nameTransformer = var1._nameTransformer;
    }

    protected UnwrappingBeanSerializer(UnwrappingBeanSerializer var1, String[] var2) {
        super(var1, var2);
        this._nameTransformer = var1._nameTransformer;
    }

    @Override
    public JsonSerializer<Object> unwrappingSerializer(NameTransformer var1) {
        return new UnwrappingBeanSerializer(this, var1);
    }

    @Override
    public boolean isUnwrappingSerializer() {
        return true;
    }

    public UnwrappingBeanSerializer withObjectIdWriter(ObjectIdWriter var1) {
        return new UnwrappingBeanSerializer(this, var1);
    }

    protected UnwrappingBeanSerializer withIgnorals(String[] var1) {
        return new UnwrappingBeanSerializer(this, var1);
    }

    @Override
    protected BeanSerializerBase asArraySerializer() {
        return this;
    }

    @Override
    public final void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._objectIdWriter != null) {
            this.serializeWithObjectId(var1, var2, var3);
        } else {
            if (this._propertyFilterId != null) {
                this.serializeFieldsFiltered(var1, var2, var3);
            } else {
                this.serializeFields(var1, var2, var3);
            }
        }
    }

    private final void serializeWithObjectId(Object var1, JsonGenerator var2, SerializerProvider var3) {
        ObjectIdWriter var4 = this._objectIdWriter;
        WritableObjectId var5 = var3.findObjectId(var1, var4.generator);
        Object var6 = var5.id;
        if (var6 != null) {
            var5.serializer.serialize(var6, var2, var3);
        } else {
            var5.serializer = var4.serializer;
            var5.id = var6 = var5.generator.generateId(var1);
            var2.writeStartObject();
            SerializedString var7 = var4.propertyName;
            if (var7 != null) {
                var2.writeFieldName(var7);
                var4.serializer.serialize(var6, var2, var3);
            }

            if (this._propertyFilterId != null) {
                this.serializeFieldsFiltered(var1, var2, var3);
            } else {
                this.serializeFields(var1, var2, var3);
            }

            var2.writeEndObject();
        }
    }

    @Override
    public String toString() {
        return "UnwrappingBeanSerializer for " + this.handledType().getName();
    }
}

