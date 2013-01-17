package com.fasterxml.jackson.databind.deser.impl;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public abstract class PropertyValue {
    public final PropertyValue next;
    public final Object value;

    protected PropertyValue(PropertyValue var1, Object var2) {
        this.next = var1;
        this.value = var2;
    }

    public abstract void assign(Object object);
}

