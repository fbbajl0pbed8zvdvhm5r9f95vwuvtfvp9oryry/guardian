package com.fasterxml.jackson.databind.ser;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.core.io.SerializedString;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.impl.BeanAsArraySerializer;
import com.fasterxml.jackson.databind.ser.impl.ObjectIdWriter;
import com.fasterxml.jackson.databind.ser.impl.UnwrappingBeanSerializer;
import com.fasterxml.jackson.databind.ser.impl.WritableObjectId;
import com.fasterxml.jackson.databind.ser.std.BeanSerializerBase;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanSerializer extends BeanSerializerBase {
    public BeanSerializer(JavaType var1, BeanSerializerBuilder var2, BeanPropertyWriter[] var3, BeanPropertyWriter[] var4) {
        super(var1, var2, var3, var4);
    }

    protected BeanSerializer(BeanSerializerBase var1) {
        super(var1);
    }

    protected BeanSerializer(BeanSerializerBase var1, ObjectIdWriter var2) {
        super(var1, var2);
    }

    protected BeanSerializer(BeanSerializerBase var1, String[] var2) {
        super(var1, var2);
    }

    public static BeanSerializer createDummy(JavaType var0) {
        return new BeanSerializer(var0, null, NO_PROPS, null);
    }

    @Override
    public JsonSerializer<Object> unwrappingSerializer(NameTransformer var1) {
        return new UnwrappingBeanSerializer(this, var1);
    }

    public BeanSerializer withObjectIdWriter(ObjectIdWriter var1) {
        return new BeanSerializer(this, var1);
    }

    protected BeanSerializer withIgnorals(String[] var1) {
        return new BeanSerializer(this, var1);
    }

    @Override
    protected BeanSerializerBase asArraySerializer() {
        return this._objectIdWriter == null && this._anyGetterWriter == null && this._propertyFilterId == null ? new BeanAsArraySerializer(this) : this;
    }

    @Override
    public final void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        if (this._objectIdWriter != null) {
            this.serializeWithObjectId(var1, var2, var3);
        } else {
            var2.writeStartObject();
            if (this._propertyFilterId != null) {
                this.serializeFieldsFiltered(var1, var2, var3);
            } else {
                this.serializeFields(var1, var2, var3);
            }

            var2.writeEndObject();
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
        return "BeanSerializer for " + this.handledType().getName();
    }
}

