package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import com.fasterxml.jackson.databind.util.NameTransformer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class FilteredBeanPropertyWriter$MultiView extends BeanPropertyWriter {
    protected final BeanPropertyWriter _delegate;
    protected final Class<?>[] _views;

    protected FilteredBeanPropertyWriter$MultiView(BeanPropertyWriter var1, Class<?>[] var2) {
        super(var1);
        this._delegate = var1;
        this._views = var2;
    }

    public FilteredBeanPropertyWriter$MultiView rename(NameTransformer var1) {
        return new FilteredBeanPropertyWriter$MultiView(this._delegate.rename(var1), this._views);
    }

    @Override
    public void assignSerializer(JsonSerializer<Object> var1) {
        this._delegate.assignSerializer(var1);
    }

    @Override
    public void assignNullSerializer(JsonSerializer<Object> var1) {
        this._delegate.assignNullSerializer(var1);
    }

    @Override
    public void serializeAsField(Object var1, JsonGenerator var2, SerializerProvider var3) {
        Class var4 = var3.getSerializationView();
        if (var4 != null) {
            int var5 = 0;
            int var6 = this._views.length;

            while (var5 < var6 && !this._views[var5].isAssignableFrom(var4)) {
                var5++;
            }

            if (var5 == var6) {
                return;
            }
        }

        this._delegate.serializeAsField(var1, var2, var3);
    }
}

