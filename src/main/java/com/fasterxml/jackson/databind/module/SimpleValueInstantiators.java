package com.fasterxml.jackson.databind.module;

import com.fasterxml.jackson.databind.BeanDescription;
import com.fasterxml.jackson.databind.DeserializationConfig;
import com.fasterxml.jackson.databind.deser.ValueInstantiator;
import com.fasterxml.jackson.databind.deser.ValueInstantiators$Base;
import com.fasterxml.jackson.databind.type.ClassKey;
import java.util.HashMap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleValueInstantiators extends ValueInstantiators$Base {
    protected HashMap<ClassKey, ValueInstantiator> _classMappings = new HashMap<>();

    public SimpleValueInstantiators addValueInstantiator(Class<?> var1, ValueInstantiator var2) {
        this._classMappings.put(new ClassKey(var1), var2);
        return this;
    }

    @Override
    public ValueInstantiator findValueInstantiator(DeserializationConfig var1, BeanDescription var2, ValueInstantiator var3) {
        ValueInstantiator var4 = this._classMappings.get(new ClassKey(var2.getBeanClass()));
        return var4 == null ? var3 : var4;
    }
}

