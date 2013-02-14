package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.ser.BeanPropertyFilter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class SimpleBeanPropertyFilter implements BeanPropertyFilter {
    protected SimpleBeanPropertyFilter() {
    }

    public static SimpleBeanPropertyFilter filterOutAllExcept(Set<String> var0) {
        return new SimpleBeanPropertyFilter$FilterExceptFilter(var0);
    }

    public static SimpleBeanPropertyFilter filterOutAllExcept(String... var0) {
        HashSet var1 = new HashSet(var0.length);
        Collections.addAll(var1, var0);
        return new SimpleBeanPropertyFilter$FilterExceptFilter(var1);
    }

    public static SimpleBeanPropertyFilter serializeAllExcept(Set<String> var0) {
        return new SimpleBeanPropertyFilter$SerializeExceptFilter(var0);
    }

    public static SimpleBeanPropertyFilter serializeAllExcept(String... var0) {
        HashSet var1 = new HashSet(var0.length);
        Collections.addAll(var1, var0);
        return new SimpleBeanPropertyFilter$SerializeExceptFilter(var1);
    }
}

