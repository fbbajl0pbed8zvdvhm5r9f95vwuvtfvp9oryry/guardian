package com.fasterxml.jackson.databind;

import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class InjectableValues$Std extends InjectableValues {
    protected final Map<String, Object> _values;

    public InjectableValues$Std() {
        this(new HashMap<>());
    }

    public InjectableValues$Std(Map<String, Object> var1) {
        this._values = var1;
    }

    public InjectableValues$Std addValue(String var1, Object var2) {
        this._values.put(var1, var2);
        return this;
    }

    public InjectableValues$Std addValue(Class<?> var1, Object var2) {
        this._values.put(var1.getName(), var2);
        return this;
    }

    @Override
    public Object findInjectableValue(Object var1, DeserializationContext var2, BeanProperty var3, Object var4) {
        if (!(var1 instanceof String)) {
            String var7 = var1 == null ? "[null]" : var1.getClass().getName();
            throw new IllegalArgumentException("Unrecognized inject value id type (" + var7 + "), expecting String");
        } else {
            String var5 = (String)var1;
            Object var6 = this._values.get(var5);
            if (var6 == null && !this._values.containsKey(var5)) {
                throw new IllegalArgumentException("No injectable id with value '" + var5 + "' found (for property '" + var3.getName() + "')");
            } else {
                return var6;
            }
        }
    }
}

