package com.fasterxml.jackson.databind.deser.impl;

import com.fasterxml.jackson.databind.deser.SettableBeanProperty;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
final class PropertyValue$Regular extends PropertyValue {
    final SettableBeanProperty _property;

    public PropertyValue$Regular(PropertyValue var1, Object var2, SettableBeanProperty var3) {
        super(var1, var2);
        this._property = var3;
    }

    @Override
    public void assign(Object var1) {
        this._property.set(var1, this.value);
    }
}

