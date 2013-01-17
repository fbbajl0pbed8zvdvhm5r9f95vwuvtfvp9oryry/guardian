package com.fasterxml.jackson.databind.deser.impl;

import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertyValue$Map extends PropertyValue {
    final Object _key;

    public PropertyValue$Map(PropertyValue var1, Object var2, Object var3) {
        super(var1, var2);
        this._key = var3;
    }

    @Override
    public void assign(Object var1) {
        ((Map)var1).put(this._key, this.value);
    }
}

