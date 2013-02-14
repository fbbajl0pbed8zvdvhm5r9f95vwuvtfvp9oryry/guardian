package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonMappingException$Reference;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.jsontype.TypeSerializer;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.ser.std.BeanSerializerBase;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class BeanAsArraySerializer extends BeanSerializerBase {
    protected final BeanSerializerBase _defaultSerializer;

    public BeanAsArraySerializer(BeanSerializerBase var1) {
        super(var1, (ObjectIdWriter)null);
        this._defaultSerializer = var1;
    }

    protected BeanAsArraySerializer(BeanSerializerBase var1, String[] var2) {
        super(var1, var2);
        this._defaultSerializer = var1;
    }

    @Override
    public JsonSerializer<Object> unwrappingSerializer(NameTransformer var1) {
        return this._defaultSerializer.unwrappingSerializer(var1);
    }

    @Override
    public boolean isUnwrappingSerializer() {
        return false;
    }

    @Override
    public BeanSerializerBase withObjectIdWriter(ObjectIdWriter var1) {
        return this._defaultSerializer.withObjectIdWriter(var1);
    }

    protected BeanAsArraySerializer withIgnorals(String[] var1) {
        return new BeanAsArraySerializer(this, var1);
    }

    @Override
    protected BeanSerializerBase asArraySerializer() {
        return this;
    }

    @Override
    public void serializeWithType(Object var1, JsonGenerator var2, SerializerProvider var3, TypeSerializer var4) {
        this._defaultSerializer.serializeWithType(var1, var2, var3, var4);
    }

    @Override
    public final void serialize(Object var1, JsonGenerator var2, SerializerProvider var3) {
        var2.writeStartArray();
        this.serializeAsArray(var1, var2, var3);
        var2.writeEndArray();
    }

    protected final void serializeAsArray(Object var1, JsonGenerator var2, SerializerProvider var3) {
        BeanPropertyWriter[] var4;
        if (this._filteredProps != null && var3.getSerializationView() != null) {
            var4 = this._filteredProps;
        } else {
            var4 = this._props;
        }

        int var5 = 0;

        try {
            for (int var6 = var4.length; var5 < var6; var5++) {
                BeanPropertyWriter var12 = var4[var5];
                if (var12 == null) {
                    var2.writeNull();
                } else {
                    var12.serializeAsColumn(var1, var2, var3);
                }
            }
        } catch (Exception var9) {
            String var11 = var5 == var4.length ? "[anySetter]" : var4[var5].getName();
            this.wrapAndThrow(var3, var9, var1, var11);
        } catch (StackOverflowError var10) {
            JsonMappingException var7 = new JsonMappingException("Infinite recursion (StackOverflowError)");
            String var8 = var5 == var4.length ? "[anySetter]" : var4[var5].getName();
            var7.prependPath(new JsonMappingException$Reference(var1, var8));
            throw var7;
        }
    }

    @Override
    public String toString() {
        return "BeanAsArraySerializer for " + this.handledType().getName();
    }
}

