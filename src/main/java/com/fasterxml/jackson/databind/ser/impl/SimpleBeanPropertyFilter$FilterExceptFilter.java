package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleBeanPropertyFilter$FilterExceptFilter extends SimpleBeanPropertyFilter {
    protected final Set<String> _propertiesToInclude;

    public SimpleBeanPropertyFilter$FilterExceptFilter(Set<String> var1) {
        this._propertiesToInclude = var1;
    }

    @Override
    public void serializeAsField(Object var1, JsonGenerator var2, SerializerProvider var3, BeanPropertyWriter var4) {
        if (this._propertiesToInclude.contains(var4.getName())) {
            var4.serializeAsField(var1, var2, var3);
        }
    }
}

