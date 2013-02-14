package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;
import com.fasterxml.jackson.databind.ser.BeanPropertyWriter;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleBeanPropertyFilter$SerializeExceptFilter extends SimpleBeanPropertyFilter {
    protected final Set<String> _propertiesToExclude;

    public SimpleBeanPropertyFilter$SerializeExceptFilter(Set<String> var1) {
        this._propertiesToExclude = var1;
    }

    @Override
    public void serializeAsField(Object var1, JsonGenerator var2, SerializerProvider var3, BeanPropertyWriter var4) {
        if (!this._propertiesToExclude.contains(var4.getName())) {
            var4.serializeAsField(var1, var2, var3);
        }
    }
}

