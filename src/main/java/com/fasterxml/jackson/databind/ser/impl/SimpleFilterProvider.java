package com.fasterxml.jackson.databind.ser.impl;

import com.fasterxml.jackson.databind.ser.BeanPropertyFilter;
import com.fasterxml.jackson.databind.ser.FilterProvider;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class SimpleFilterProvider extends FilterProvider {
    protected final Map<String, BeanPropertyFilter> _filtersById;
    protected BeanPropertyFilter _defaultFilter;
    protected boolean _cfgFailOnUnknownId = true;

    public SimpleFilterProvider() {
        this(new HashMap<>());
    }

    public SimpleFilterProvider(Map<String, BeanPropertyFilter> var1) {
        this._filtersById = var1;
    }

    public SimpleFilterProvider setDefaultFilter(BeanPropertyFilter var1) {
        this._defaultFilter = var1;
        return this;
    }

    public BeanPropertyFilter getDefaultFilter() {
        return this._defaultFilter;
    }

    public SimpleFilterProvider setFailOnUnknownId(boolean var1) {
        this._cfgFailOnUnknownId = var1;
        return this;
    }

    public boolean willFailOnUnknownId() {
        return this._cfgFailOnUnknownId;
    }

    public SimpleFilterProvider addFilter(String var1, BeanPropertyFilter var2) {
        this._filtersById.put(var1, var2);
        return this;
    }

    public BeanPropertyFilter removeFilter(String var1) {
        return this._filtersById.remove(var1);
    }

    @Override
    public BeanPropertyFilter findFilter(Object var1) {
        BeanPropertyFilter var2 = this._filtersById.get(var1);
        if (var2 == null) {
            var2 = this._defaultFilter;
            if (var2 == null && this._cfgFailOnUnknownId) {
                throw new IllegalArgumentException("No filter configured with id '" + var1 + "' (type " + var1.getClass().getName() + ")");
            }
        }

        return var2;
    }
}

